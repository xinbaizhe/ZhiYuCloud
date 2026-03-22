package com.zhiyu.controller.admin;

import com.zhiyu.common.dto.UserDTO;
import com.zhiyu.common.result.Result;
import com.zhiyu.entity.config.SysUser;
import com.zhiyu.service.UserManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户增删改查、角色分配")
public class UserController {

    private final UserManagementService userManagementService;

    @GetMapping
    @Operation(summary = "获取用户列表")
    public Result<List<SysUser>> getUserList() {
        return Result.success(userManagementService.getUserList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取用户详情")
    public Result<UserDTO> getUserById(@PathVariable Long id) {
        return Result.success(userManagementService.getUserById(id));
    }

    @PostMapping
    @Operation(summary = "创建用户")
    public Result<Void> createUser(@RequestBody UserDTO userDTO) {
        userManagementService.createUser(userDTO);
        return Result.success("创建成功");
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新用户")
    public Result<Void> updateUser(@PathVariable Long id, @RequestBody UserDTO userDTO) {
        userDTO.setId(id);
        userManagementService.updateUser(userDTO);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userManagementService.deleteUser(id);
        return Result.success("删除成功");
    }

    @PutMapping("/{id}/password")
    @Operation(summary = "重置用户密码")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestParam String newPassword) {
        userManagementService.resetPassword(id, newPassword);
        return Result.success("密码重置成功");
    }

    @PutMapping("/{id}/roles")
    @Operation(summary = "分配用户角色")
    public Result<Void> assignRoles(@PathVariable Long id, @RequestBody List<Long> roleIds) {
        userManagementService.assignRoles(id, roleIds);
        return Result.success("角色分配成功");
    }
}
