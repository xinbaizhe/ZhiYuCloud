package com.zhiyu.service;

import com.zhiyu.common.dto.RoleDTO;
import com.zhiyu.entity.config.SysRole;

import java.util.List;

/**
 * 角色管理服务接口
 */
public interface RoleManagementService {

    /**
     * 获取角色列表
     */
    List<SysRole> getRoleList();

    /**
     * 根据ID获取角色详情
     */
    RoleDTO getRoleById(Long id);

    /**
     * 创建角色
     */
    void createRole(RoleDTO roleDTO);

    /**
     * 更新角色
     */
    void updateRole(RoleDTO roleDTO);

    /**
     * 删除角色
     */
    void deleteRole(Long id);

    /**
     * 分配角色权限
     */
    void assignPermissions(Long roleId, List<Long> permissionIds);
}
