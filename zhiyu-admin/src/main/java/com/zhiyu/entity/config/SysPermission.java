package com.zhiyu.entity.config;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统权限实体 (菜单+按钮权限)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_permission")
public class SysPermission {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String permissionCode;

    private String permissionName;

    private Long parentId; // 父权限ID，0表示顶级

    private String permissionType; // menu/button/api

    private String path; // 路由路径

    private String component; // 组件路径

    private String icon; // 图标

    private Integer sortOrder; // 排序

    private Integer status; // 0:禁用 1:启用

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    // 非数据库字段，用于前端树形展示
    @TableField(exist = false)
    private List<SysPermission> children;
}
