package com.zhiyu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.zhiyu.common.dto.UserDTO;
import com.zhiyu.common.exception.BusinessException;
import com.zhiyu.entity.config.SysRole;
import com.zhiyu.entity.config.SysUser;
import com.zhiyu.entity.config.SysUserRole;
import com.zhiyu.mapper.SysRoleMapper;
import com.zhiyu.mapper.SysUserMapper;
import com.zhiyu.mapper.SysUserRoleMapper;
import com.zhiyu.service.UserManagementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户管理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserManagementServiceImpl implements UserManagementService {

    private final SysUserMapper sysUserMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMapper sysRoleMapper;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    @Value("${security.login.default-password:Admin@123456}")
    private String defaultPassword;

    @Override
    public List<SysUser> getUserList() {
        return sysUserMapper.selectList(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getDeleted, 0)
                .orderByDesc(SysUser::getCreateTime));
    }

    @Override
    public UserDTO getUserById(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 查询用户关联的角色
        List<Long> roleIds = sysUserRoleMapper.selectRoleIdsByUserId(id);

        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .email(user.getEmail())
                .phone(user.getPhone())
                .avatar(user.getAvatar())
                .status(user.getStatus())
                .roleIds(roleIds)
                .build();
    }

    @Override
    @Transactional
    public void createUser(UserDTO userDTO) {
        // 检查用户名唯一性
        SysUser existUser = sysUserMapper.selectByUsername(userDTO.getUsername());
        if (existUser != null) {
            throw new BusinessException("用户名已存在");
        }

        SysUser user = SysUser.builder()
                .username(userDTO.getUsername())
                .password(passwordEncoder.encode(defaultPassword))
                .nickname(userDTO.getNickname())
                .email(userDTO.getEmail())
                .phone(userDTO.getPhone())
                .status(userDTO.getStatus() != null ? userDTO.getStatus() : 1)
                .build();

        sysUserMapper.insert(user);

        // 分配角色
        if (userDTO.getRoleIds() != null && !userDTO.getRoleIds().isEmpty()) {
            assignRoles(user.getId(), userDTO.getRoleIds());
        }

        log.info("【安全审计】创建用户: {}, ID: {}", userDTO.getUsername(), user.getId());
    }

    @Override
    @Transactional
    public void updateUser(UserDTO userDTO) {
        // 使用 LambdaUpdateWrapper 直接构建更新，避免先查询再修改实体
        LambdaUpdateWrapper<SysUser> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(SysUser::getId, userDTO.getId());

        if (userDTO.getNickname() != null) {
            updateWrapper.set(SysUser::getNickname, userDTO.getNickname());
        }
        if (userDTO.getEmail() != null) {
            updateWrapper.set(SysUser::getEmail, userDTO.getEmail());
        }
        if (userDTO.getPhone() != null) {
            updateWrapper.set(SysUser::getPhone, userDTO.getPhone());
        }
        if (userDTO.getStatus() != null) {
            updateWrapper.set(SysUser::getStatus, userDTO.getStatus());
        }

        int rows = sysUserMapper.update(null, updateWrapper);
        if (rows == 0) {
            throw new BusinessException("用户不存在");
        }

        // 更新角色关联
        if (userDTO.getRoleIds() != null) {
            assignRoles(userDTO.getId(), userDTO.getRoleIds());
        }

        log.info("【安全审计】更新用户: ID={}", userDTO.getId());
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 不能删除自己
        // 这里简单检查，可以改进为从SecurityContext获取当前用户
        if ("admin".equals(user.getUsername())) {
            throw new BusinessException("不能删除管理员账号");
        }

        sysUserMapper.deleteById(id);
        sysUserRoleMapper.deleteByUserId(id);

        log.info("【安全审计】删除用户: {}, ID: {}", user.getUsername(), id);
    }

    @Override
    @Transactional
    public void resetPassword(Long id, String newPassword) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        sysUserMapper.updateById(user);

        log.info("【安全审计】重置用户密码: {}, ID: {}", user.getUsername(), id);
    }

    @Override
    @Transactional
    public void assignRoles(Long userId, List<Long> roleIds) {
        // 删除旧的角色关联
        sysUserRoleMapper.deleteByUserId(userId);

        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }

        // 验证所有角色存在
        for (Long roleId : roleIds) {
            SysRole role = sysRoleMapper.selectById(roleId);
            if (role == null) {
                throw new BusinessException("角色不存在: " + roleId);
            }
        }

        // 批量插入用户角色关联
        String sql = "INSERT INTO sys_user_role (user_id, role_id) VALUES (?, ?)";
        List<Object[]> batchArgs = roleIds.stream()
                .map(roleId -> new Object[]{userId, roleId})
                .toList();
        jdbcTemplate.batchUpdate(sql, batchArgs);
    }
}
