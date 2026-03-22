package com.zhiyu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyu.common.dto.RoleDTO;
import com.zhiyu.common.exception.BusinessException;
import com.zhiyu.entity.config.SysPermission;
import com.zhiyu.entity.config.SysRole;
import com.zhiyu.entity.config.SysRolePermission;
import com.zhiyu.mapper.SysPermissionMapper;
import com.zhiyu.mapper.SysRoleMapper;
import com.zhiyu.mapper.SysRolePermissionMapper;
import com.zhiyu.service.RoleManagementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 角色管理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleManagementServiceImpl implements RoleManagementService {

    private final SysRoleMapper sysRoleMapper;
    private final SysRolePermissionMapper sysRolePermissionMapper;
    private final SysPermissionMapper sysPermissionMapper;

    @Override
    public List<SysRole> getRoleList() {
        return sysRoleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getDeleted, 0)
                .orderByDesc(SysRole::getCreateTime));
    }

    @Override
    public RoleDTO getRoleById(Long id) {
        SysRole role = sysRoleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }

        // 查询角色关联的权限
        List<Long> permissionIds = sysPermissionMapper.selectPermissionIdsByRoleId(id);

        return RoleDTO.builder()
                .id(role.getId())
                .roleCode(role.getRoleCode())
                .roleName(role.getRoleName())
                .description(role.getDescription())
                .status(role.getStatus())
                .permissionIds(permissionIds)
                .build();
    }

    @Override
    @Transactional
    public void createRole(RoleDTO roleDTO) {
        // 检查角色代码唯一性
        SysRole existRole = sysRoleMapper.selectOne(
                new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getRoleCode, roleDTO.getRoleCode())
                        .eq(SysRole::getDeleted, 0));
        if (existRole != null) {
            throw new BusinessException("角色代码已存在");
        }

        SysRole role = SysRole.builder()
                .roleCode(roleDTO.getRoleCode())
                .roleName(roleDTO.getRoleName())
                .description(roleDTO.getDescription())
                .status(roleDTO.getStatus() != null ? roleDTO.getStatus() : 1)
                .build();

        sysRoleMapper.insert(role);

        // 分配权限
        if (roleDTO.getPermissionIds() != null && !roleDTO.getPermissionIds().isEmpty()) {
            assignPermissions(role.getId(), roleDTO.getPermissionIds());
        }

        log.info("【安全审计】创建角色: {}, ID: {}", roleDTO.getRoleCode(), role.getId());
    }

    @Override
    @Transactional
    public void updateRole(RoleDTO roleDTO) {
        SysRole role = sysRoleMapper.selectById(roleDTO.getId());
        if (role == null) {
            throw new BusinessException("角色不存在");
        }

        role.setRoleName(roleDTO.getRoleName());
        role.setDescription(roleDTO.getDescription());
        role.setStatus(roleDTO.getStatus());

        sysRoleMapper.updateById(role);

        // 更新权限关联
        if (roleDTO.getPermissionIds() != null) {
            assignPermissions(roleDTO.getId(), roleDTO.getPermissionIds());
        }

        log.info("【安全审计】更新角色: {}, ID: {}", role.getRoleCode(), role.getId());
    }

    @Override
    @Transactional
    public void deleteRole(Long id) {
        SysRole role = sysRoleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }

        // 不能删除admin角色
        if ("admin".equals(role.getRoleCode())) {
            throw new BusinessException("不能删除管理员角色");
        }

        sysRoleMapper.deleteById(id);
        sysRolePermissionMapper.deleteByRoleId(id);

        log.info("【安全审计】删除角色: {}, ID: {}", role.getRoleCode(), id);
    }

    @Override
    @Transactional
    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        // 删除旧的角色权限关联
        sysRolePermissionMapper.deleteByRoleId(roleId);

        // 添加新的角色权限关联
        for (Long permissionId : permissionIds) {
            SysPermission permission = sysPermissionMapper.selectById(permissionId);
            if (permission == null) {
                throw new BusinessException("权限不存在: " + permissionId);
            }
            SysRolePermission rolePermission = SysRolePermission.builder()
                    .roleId(roleId)
                    .permissionId(permissionId)
                    .build();
            sysRolePermissionMapper.insert(rolePermission);
        }
    }
}
