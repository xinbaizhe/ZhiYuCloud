package com.zhiyu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyu.common.dto.MenuDTO;
import com.zhiyu.common.exception.BusinessException;
import com.zhiyu.entity.config.SysPermission;
import com.zhiyu.mapper.SysPermissionMapper;
import com.zhiyu.mapper.SysRolePermissionMapper;
import com.zhiyu.mapper.SysUserRoleMapper;
import com.zhiyu.service.MenuManagementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 菜单权限管理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MenuManagementServiceImpl implements MenuManagementService {

    private final SysPermissionMapper sysPermissionMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRolePermissionMapper sysRolePermissionMapper;

    @Override
    public List<SysPermission> getMenuTree() {
        List<SysPermission> allMenus = sysPermissionMapper.selectAllMenus();
        return buildTree(allMenus, 0L);
    }

    @Override
    public MenuDTO getMenuById(Long id) {
        SysPermission permission = sysPermissionMapper.selectById(id);
        if (permission == null) {
            throw new BusinessException("菜单不存在");
        }

        return MenuDTO.builder()
                .id(permission.getId())
                .permissionCode(permission.getPermissionCode())
                .permissionName(permission.getPermissionName())
                .parentId(permission.getParentId())
                .permissionType(permission.getPermissionType())
                .path(permission.getPath())
                .component(permission.getComponent())
                .icon(permission.getIcon())
                .sortOrder(permission.getSortOrder())
                .status(permission.getStatus())
                .build();
    }

    @Override
    @Transactional
    public void createMenu(MenuDTO menuDTO) {
        // 检查权限代码唯一性
        SysPermission existPermission = sysPermissionMapper.selectOne(
                new LambdaQueryWrapper<SysPermission>()
                        .eq(SysPermission::getPermissionCode, menuDTO.getPermissionCode())
                        .eq(SysPermission::getDeleted, 0));
        if (existPermission != null) {
            throw new BusinessException("权限代码已存在");
        }

        SysPermission permission = SysPermission.builder()
                .permissionCode(menuDTO.getPermissionCode())
                .permissionName(menuDTO.getPermissionName())
                .parentId(menuDTO.getParentId() != null ? menuDTO.getParentId() : 0)
                .permissionType(menuDTO.getPermissionType() != null ? menuDTO.getPermissionType() : "menu")
                .path(menuDTO.getPath())
                .component(menuDTO.getComponent())
                .icon(menuDTO.getIcon())
                .sortOrder(menuDTO.getSortOrder() != null ? menuDTO.getSortOrder() : 0)
                .status(menuDTO.getStatus() != null ? menuDTO.getStatus() : 1)
                .build();

        sysPermissionMapper.insert(permission);

        log.info("【安全审计】创建菜单: {}, ID: {}", menuDTO.getPermissionCode(), permission.getId());
    }

    @Override
    @Transactional
    public void updateMenu(MenuDTO menuDTO) {
        SysPermission permission = sysPermissionMapper.selectById(menuDTO.getId());
        if (permission == null) {
            throw new BusinessException("菜单不存在");
        }

        permission.setPermissionName(menuDTO.getPermissionName());
        permission.setParentId(menuDTO.getParentId() != null ? menuDTO.getParentId() : 0);
        permission.setPermissionType(menuDTO.getPermissionType());
        permission.setPath(menuDTO.getPath());
        permission.setComponent(menuDTO.getComponent());
        permission.setIcon(menuDTO.getIcon());
        permission.setSortOrder(menuDTO.getSortOrder());
        permission.setStatus(menuDTO.getStatus());

        sysPermissionMapper.updateById(permission);

        log.info("【安全审计】更新菜单: {}, ID: {}", permission.getPermissionCode(), permission.getId());
    }

    @Override
    @Transactional
    public void deleteMenu(Long id) {
        SysPermission permission = sysPermissionMapper.selectById(id);
        if (permission == null) {
            throw new BusinessException("菜单不存在");
        }

        // 检查是否有子菜单
        long childCount = sysPermissionMapper.selectCount(
                new LambdaQueryWrapper<SysPermission>()
                        .eq(SysPermission::getParentId, id)
                        .eq(SysPermission::getDeleted, 0));
        if (childCount > 0) {
            throw new BusinessException("请先删除子菜单");
        }

        sysPermissionMapper.deleteById(id);

        log.info("【安全审计】删除菜单: {}, ID: {}", permission.getPermissionCode(), id);
    }

    @Override
    public List<MenuDTO> getUserMenus(Long userId) {
        // 查询用户关联的角色
        List<Long> roleIds = sysUserRoleMapper.selectRoleIdsByUserId(userId);
        if (roleIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 查询所有菜单权限
        List<SysPermission> allMenus = sysPermissionMapper.selectAllMenus();

        // 过滤出用户有权限的菜单
        List<SysPermission> userMenus = allMenus.stream()
                .filter(menu -> hasPermission(roleIds, menu.getId()))
                .collect(Collectors.toList());

        // 构建树形结构
        List<SysPermission> menuTree = buildTree(userMenus, 0L);

        // 转换为DTO
        return convertToDto(menuTree);
    }

    private boolean hasPermission(List<Long> roleIds, Long permissionId) {
        if (roleIds == null || roleIds.isEmpty()) {
            return false;
        }
        // 批量查询所有权限，避免 N+1 问题
        Set<Long> allPermissionIds = new HashSet<>();
        for (Long roleId : roleIds) {
            List<Long> permissionIds = sysRolePermissionMapper.selectPermissionIdsByRoleId(roleId);
            allPermissionIds.addAll(permissionIds);
        }
        return allPermissionIds.contains(permissionId);
    }

    private List<SysPermission> buildTree(List<SysPermission> permissions, Long parentId) {
        return permissions.stream()
                .filter(p -> p.getParentId().equals(parentId))
                .peek(p -> p.setChildren(buildTree(permissions, p.getId())))
                .collect(Collectors.toList());
    }

    private List<MenuDTO> convertToDto(List<SysPermission> permissions) {
        return permissions.stream()
                .map(this::convertSingleToDto)
                .collect(Collectors.toList());
    }

    private MenuDTO convertSingleToDto(SysPermission permission) {
        return MenuDTO.builder()
                .id(permission.getId())
                .permissionCode(permission.getPermissionCode())
                .permissionName(permission.getPermissionName())
                .parentId(permission.getParentId())
                .permissionType(permission.getPermissionType())
                .path(permission.getPath())
                .component(permission.getComponent())
                .icon(permission.getIcon())
                .sortOrder(permission.getSortOrder())
                .status(permission.getStatus())
                .children(permission.getChildren() != null ? convertToDto(permission.getChildren()) : new ArrayList<>())
                .build();
    }
}
