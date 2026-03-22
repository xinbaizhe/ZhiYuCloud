package com.zhiyu.service;

import com.zhiyu.common.dto.MenuDTO;
import com.zhiyu.entity.config.SysPermission;

import java.util.List;

/**
 * 菜单权限管理服务接口
 */
public interface MenuManagementService {

    /**
     * 获取菜单树形列表
     */
    List<SysPermission> getMenuTree();

    /**
     * 根据ID获取菜单详情
     */
    MenuDTO getMenuById(Long id);

    /**
     * 创建菜单
     */
    void createMenu(MenuDTO menuDTO);

    /**
     * 更新菜单
     */
    void updateMenu(MenuDTO menuDTO);

    /**
     * 删除菜单
     */
    void deleteMenu(Long id);

    /**
     * 获取用户菜单权限（用于前端动态生成菜单）
     */
    List<MenuDTO> getUserMenus(Long userId);
}
