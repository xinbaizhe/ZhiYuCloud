package com.zhiyu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyu.common.dto.LoginDTO;
import com.zhiyu.common.dto.RegisterDTO;
import com.zhiyu.common.dto.UserInfoDTO;
import com.zhiyu.common.exception.BusinessException;
import com.zhiyu.entity.config.SysUser;
import com.zhiyu.mapper.SysUserMapper;
import com.zhiyu.service.AuthService;
import com.zhiyu.util.JwtUtils;
import com.zhiyu.util.RequestContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现 - 专注登录、注册、登出等业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;
    private final RedisTemplate<String, Object> redisTemplate;

    // 登录失败锁定配置
    @Value("${security.login.max-fail-count:5}")
    private int maxFailCount;

    @Value("${security.login.lock-duration:900}")
    private int lockDuration;

    @Value("${security.login.fail-count-expire:3600}")
    private int failCountExpire;

    @Value("${jwt.expiration:86400000}")
    private Long expiration;

    @Value("${jwt.token.blacklist-prefix:token:blacklist:}")
    private String blacklistPrefix;

    // Redis键前缀
    private static final String LOGIN_FAIL_COUNT_KEY = "security:login:fail:";
    private static final String LOGIN_LOCK_KEY = "security:login:lock:";
    private static final String LOGIN_SUCCESS_KEY = "security:login:success:";

    @Override
    public LoginResult login(LoginDTO loginDTO) {
        String username = loginDTO.getUsername();
        String clientIp = getClientIp();

        log.info("用户尝试登录: {}, IP: {}", username, clientIp);

        // 1. 检查是否已被锁定
        String lockKey = LOGIN_LOCK_KEY + username;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(lockKey))) {
            Long ttl = redisTemplate.getExpire(lockKey, TimeUnit.SECONDS);
            log.warn("登录被拒绝，用户已被锁定: {}, 剩余时间: {}秒", username, ttl);
            throw new BusinessException(403, "账户已被锁定，请在" + (ttl != null ? ttl : lockDuration) + "秒后重试");
        }

        // 2. 检查失败次数
        String failCountKey = LOGIN_FAIL_COUNT_KEY + username;
        Object failCountObj = redisTemplate.opsForValue().get(failCountKey);
        int failCount = failCountObj != null ? Integer.parseInt(failCountObj.toString()) : 0;

        if (failCount >= maxFailCount) {
            redisTemplate.opsForValue().set(lockKey, clientIp, lockDuration, TimeUnit.SECONDS);
            redisTemplate.delete(failCountKey);
            log.warn("用户登录失败次数过多，已被锁定: {}, 失败次数: {}", username, failCount);
            log.warn("【安全审计】账户被锁定 - 用户: {}, IP: {}, 失败次数: {}", username, clientIp, failCount);
            throw new BusinessException(403, "登录失败次数过多，账户已被锁定" + lockDuration + "秒");
        }

        try {
            // 3. 执行认证
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, loginDTO.getPassword())
            );

            // 4. 认证成功 - 清除失败计数
            clearLoginFailCount(username);

            // 5. 查询用户信息
            SysUser user = sysUserMapper.selectByUsername(username);
            if (user == null) {
                throw new BusinessException("用户不存在");
            }

            // 6. 更新登录信息
            user.setLastLoginTime(LocalDateTime.now());
            user.setLastLoginIp(clientIp);
            sysUserMapper.updateById(user);

            // 7. 生成Token
            String token = jwtUtils.generateToken(user.getId(), user.getUsername(), clientIp);

            // 8. 记录成功登录
            recordLoginSuccess(username, clientIp);

            // 9. 获取用户信息
            UserInfoDTO userInfo = getUserInfo(user.getUsername());

            log.info("用户登录成功: {}, IP: {}", username, clientIp);
            log.info("【安全审计】用户登录成功 - 用户: {}, IP: {}, 时间: {}", username, clientIp, LocalDateTime.now());

            return new LoginResult(token, "Bearer", expiration / 1000, userInfo);

        } catch (BadCredentialsException e) {
            handleLoginFail(username, clientIp);
            log.warn("用户登录失败，用户名或密码错误: {}, IP: {}", username, clientIp);
            throw new BusinessException(401, "用户名或密码错误");
        } catch (LockedException e) {
            log.warn("用户登录被拒绝，账户已锁定: {}, IP: {}", username, clientIp);
            throw new BusinessException(403, e.getMessage());
        }
    }

    private void handleLoginFail(String username, String clientIp) {
        String failCountKey = LOGIN_FAIL_COUNT_KEY + username;
        Long newCount = redisTemplate.opsForValue().increment(failCountKey);

        if (newCount != null && newCount == 1) {
            redisTemplate.expire(failCountKey, failCountExpire, TimeUnit.SECONDS);
        }

        Object countObj = redisTemplate.opsForValue().get(failCountKey);
        int currentCount = countObj != null ? Integer.parseInt(countObj.toString()) : 0;

        if (currentCount >= maxFailCount) {
            String lockKey = LOGIN_LOCK_KEY + username;
            redisTemplate.opsForValue().set(lockKey, clientIp, lockDuration, TimeUnit.SECONDS);
            log.warn("【安全审计】账户被自动锁定 - 用户: {}, IP: {}, 失败次数: {}", username, clientIp, currentCount);
        } else {
            int remainingAttempts = maxFailCount - currentCount;
            log.warn("登录失败，还剩 {} 次尝试机会: {}, IP: {}", remainingAttempts, username, clientIp);
        }
    }

    private void clearLoginFailCount(String username) {
        String failCountKey = LOGIN_FAIL_COUNT_KEY + username;
        redisTemplate.delete(failCountKey);
    }

    private void recordLoginSuccess(String username, String clientIp) {
        String successKey = LOGIN_SUCCESS_KEY + username;
        redisTemplate.opsForValue().set(successKey, clientIp + ":" + System.currentTimeMillis(), 30, TimeUnit.DAYS);
        clearLoginFailCount(username);
    }

    @Override
    public void register(RegisterDTO registerDTO) {
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new BusinessException("两次密码输入不一致");
        }

        validatePasswordStrength(registerDTO.getPassword());

        SysUser existUser = sysUserMapper.selectByUsername(registerDTO.getUsername());
        if (existUser != null) {
            throw new BusinessException("用户名已存在");
        }

        if (StringUtils.hasText(registerDTO.getEmail())) {
            Long count = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getEmail, registerDTO.getEmail())
                    .eq(SysUser::getDeleted, 0));
            if (count > 0) {
                throw new BusinessException("邮箱已被注册");
            }
        }

        SysUser user = SysUser.builder()
                .username(registerDTO.getUsername())
                .password(passwordEncoder.encode(registerDTO.getPassword()))
                .nickname(registerDTO.getNickname() != null ? registerDTO.getNickname() : registerDTO.getUsername())
                .email(registerDTO.getEmail())
                .phone(registerDTO.getPhone())
                .status(1)
                .build();

        sysUserMapper.insert(user);

        log.info("【安全审计】新用户注册 - 用户名: {}, 时间: {}", registerDTO.getUsername(), LocalDateTime.now());
    }

    private void validatePasswordStrength(String password) {
        if (password == null || password.length() < 8) {
            throw new BusinessException("密码长度至少8位");
        }

        boolean hasUpper = false, hasLower = false, hasDigit = false, hasSpecial = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else hasSpecial = true;
        }

        int strength = 0;
        if (hasUpper) strength++;
        if (hasLower) strength++;
        if (hasDigit) strength++;
        if (hasSpecial) strength++;

        if (strength < 3) {
            throw new BusinessException("密码必须包含大小写字母、数字和特殊字符中的至少3种");
        }
    }

    @Override
    public void logout(String token) {
        if (StringUtils.hasText(token)) {
            String blacklistKey = blacklistPrefix + token;
            redisTemplate.opsForValue().set(blacklistKey, "logout", expiration, TimeUnit.MILLISECONDS);
            String username = jwtUtils.getUsernameFromToken(token);
            log.info("【安全审计】用户登出 - 用户: {}, 时间: {}", username, LocalDateTime.now());
        }
    }

    @Override
    public UserInfoDTO getUserInfo(String username) {
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        List<String> roles = sysUserMapper.selectRolesByUserId(user.getId());
        Set<String> permissions = sysUserMapper.selectPermissionsByUserId(user.getId());

        return UserInfoDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .email(maskEmail(user.getEmail()))
                .phone(maskPhone(user.getPhone()))
                .avatar(user.getAvatar())
                .roles(roles)
                .permissions(permissions)
                .lastLoginTime(user.getLastLoginTime())
                .lastLoginIp(user.getLastLoginIp())
                .build();
    }

    private String maskEmail(String email) {
        if (!StringUtils.hasText(email)) return email;
        int atIndex = email.indexOf('@');
        if (atIndex <= 1) return "***" + email.substring(atIndex);
        return email.substring(0, 2) + "***" + email.substring(atIndex);
    }

    private String maskPhone(String phone) {
        if (!StringUtils.hasText(phone) || phone.length() < 7) return "***";
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    @Override
    public LoginResult refreshToken(String oldToken) {
        if (!StringUtils.hasText(oldToken) || !jwtUtils.validateToken(oldToken)) {
            throw new BusinessException(401, "无效的Token");
        }

        String blacklistKey = blacklistPrefix + oldToken;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(blacklistKey))) {
            log.warn("尝试使用已失效的Token刷新");
            throw new BusinessException(401, "Token已失效，请重新登录");
        }

        String username = jwtUtils.getUsernameFromToken(oldToken);
        Long userId = jwtUtils.getUserIdFromToken(oldToken);
        String clientIp = getClientIp();

        String newToken = jwtUtils.generateToken(userId, username, clientIp);
        redisTemplate.opsForValue().set(blacklistKey, "refreshed", expiration, TimeUnit.MILLISECONDS);

        UserInfoDTO userInfo = getUserInfo(username);
        log.info("【安全审计】Token刷新 - 用户: {}, IP: {}", username, clientIp);

        return new LoginResult(newToken, "Bearer", expiration / 1000, userInfo);
    }

    private String getClientIp() {
        String ip = RequestContextHolder.getClientIp();
        if (StringUtils.hasText(ip)) {
            return ip;
        }
        return "0.0.0.0";
    }
}
