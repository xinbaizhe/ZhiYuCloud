package com.zhiyu.controller.admin;

import com.zhiyu.common.dto.RoleDTO;
import com.zhiyu.common.result.Result;
import com.zhiyu.entity.config.SysRole;
import com.zhiyu.service.RoleManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/roles")
@RequiredArgsConstructor
@Tag(name = "角色管理", description = "角色增删改查、权限分配")
public class RoleController {

    private final RoleManagementService roleManagementService;

    @GetMapping
    @Operation(summary = "获取角色列表")
    public Result<List<SysRole>> getRoleList() {
        return Result.success(roleManagementService.getRoleList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取角色详情")
    public Result<RoleDTO> getRoleById(@PathVariable Long id) {
        return Result.success(roleManagementService.getRoleById(id));
    }

    @PostMapping
    @Operation(summary = "创建角色")
    public Result<Void> createRole(@RequestBody RoleDTO roleDTO) {
        roleManagementService.createRole(roleDTO);
        return Result.success("创建成功");
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新角色")
    public Result<Void> updateRole(@PathVariable Long id, @RequestBody RoleDTO roleDTO) {
        roleDTO.setId(id);
        roleManagementService.updateRole(roleDTO);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除角色")
    public Result<Void> deleteRole(@PathVariable Long id) {
        roleManagementService.deleteRole(id);
        return Result.success("删除成功");
    }

    @PutMapping("/{id}/permissions")
    @Operation(summary = "分配角色权限")
    public Result<Void> assignPermissions(@PathVariable Long id, @RequestBody List<Long> permissionIds) {
        roleManagementService.assignPermissions(id, permissionIds);
        return Result.success("权限分配成功");
    }
}
