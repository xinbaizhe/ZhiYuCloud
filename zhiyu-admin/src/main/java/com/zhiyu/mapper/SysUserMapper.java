package com.zhiyu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhiyu.entity.config.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Set;

/**
 * 系统用户Mapper
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 根据用户名查询用户
     */
    @Select("SELECT * FROM sys_user WHERE username = #{username} AND deleted = 0")
    SysUser selectByUsername(@Param("username") String username);

    /**
     * 根据用户ID查询角色列表
     */
    @Select("SELECT r.role_name FROM sys_role r " +
           "INNER JOIN sys_user_role ur ON r.id = ur.role_id " +
           "WHERE ur.user_id = #{userId} AND r.status = 1 AND r.deleted = 0")
    List<String> selectRolesByUserId(@Param("userId") Long userId);

    /**
     * 根据用户ID查询权限列表
     */
    @Select("SELECT DISTINCT p.permission_code FROM sys_permission p " +
           "INNER JOIN sys_role_permission rp ON p.id = rp.permission_id " +
           "INNER JOIN sys_user_role ur ON rp.role_id = ur.role_id " +
           "WHERE ur.user_id = #{userId} AND p.status = 1 AND p.deleted = 0")
    Set<String> selectPermissionsByUserId(@Param("userId") Long userId);
}
