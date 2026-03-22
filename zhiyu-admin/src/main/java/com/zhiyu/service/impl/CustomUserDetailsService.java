package com.zhiyu.service.impl;

import com.zhiyu.entity.config.SysUser;
import com.zhiyu.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 用户详情服务 - 专门负责加载用户信息
 * 从AuthServiceImpl分离，避免循环依赖
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final SysUserMapper sysUserMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String LOGIN_LOCK_KEY = "security:login:lock:";
    private static final int DEFAULT_LOCK_DURATION = 900;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 查询用户，忽略删除状态
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在");
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            log.warn("尝试登录已禁用用户: {}", username);
            throw new LockedException("用户已被禁用");
        }

        // 检查是否被锁定
        String lockKey = LOGIN_LOCK_KEY + username;
        Boolean isLocked = redisTemplate.hasKey(lockKey);
        if (Boolean.TRUE.equals(isLocked)) {
            Long ttl = redisTemplate.getExpire(lockKey, TimeUnit.SECONDS);
            log.warn("用户 {} 尝试登录，但账户已被锁定，剩余锁定时间: {}秒", username, ttl);
            throw new LockedException("账户已被锁定，请在" + (ttl != null ? ttl : DEFAULT_LOCK_DURATION) + "秒后重试");
        }

        // 获取用户角色
        var roles = sysUserMapper.selectRolesByUserId(user.getId());

        return User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(roles.stream()
                        .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                        .collect(Collectors.toList()))
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(user.getStatus() == 0)
                .build();
    }
}
