package com.zhiyu.service;

import com.zhiyu.common.dto.UserDTO;
import com.zhiyu.entity.config.SysUser;

import java.util.List;

/**
 * 用户管理服务接口
 */
public interface UserManagementService {

    /**
     * 获取用户列表
     */
    List<SysUser> getUserList();

    /**
     * 根据ID获取用户详情
     */
    UserDTO getUserById(Long id);

    /**
     * 创建用户
     */
    void createUser(UserDTO userDTO);

    /**
     * 更新用户
     */
    void updateUser(UserDTO userDTO);

    /**
     * 删除用户
     */
    void deleteUser(Long id);

    /**
     * 重置用户密码
     */
    void resetPassword(Long id, String newPassword);

    /**
     * 分配用户角色
     */
    void assignRoles(Long userId, List<Long> roleIds);
}
