package com.zhiyu.controller.admin;

import com.zhiyu.common.dto.MenuDTO;
import com.zhiyu.common.result.Result;
import com.zhiyu.entity.config.SysPermission;
import com.zhiyu.service.MenuManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜单权限管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/menus")
@RequiredArgsConstructor
@Tag(name = "菜单管理", description = "菜单增删改查、树形结构")
public class MenuController {

    private final MenuManagementService menuManagementService;

    @GetMapping("/tree")
    @Operation(summary = "获取菜单树形列表")
    public Result<List<SysPermission>> getMenuTree() {
        return Result.success(menuManagementService.getMenuTree());
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取菜单详情")
    public Result<MenuDTO> getMenuById(@PathVariable Long id) {
        return Result.success(menuManagementService.getMenuById(id));
    }

    @PostMapping
    @Operation(summary = "创建菜单")
    public Result<Void> createMenu(@RequestBody MenuDTO menuDTO) {
        menuManagementService.createMenu(menuDTO);
        return Result.success("创建成功");
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新菜单")
    public Result<Void> updateMenu(@PathVariable Long id, @RequestBody MenuDTO menuDTO) {
        menuDTO.setId(id);
        menuManagementService.updateMenu(menuDTO);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除菜单")
    public Result<Void> deleteMenu(@PathVariable Long id) {
        menuManagementService.deleteMenu(id);
        return Result.success("删除成功");
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "获取用户菜单权限")
    public Result<List<MenuDTO>> getUserMenus(@PathVariable Long userId) {
        return Result.success(menuManagementService.getUserMenus(userId));
    }
}
