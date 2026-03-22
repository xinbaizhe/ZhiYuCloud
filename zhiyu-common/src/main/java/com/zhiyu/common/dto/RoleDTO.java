package com.zhiyu.common.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.util.List;

/**
 * 角色管理DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleDTO {

    private Long id;

    private String roleCode;

    private String roleName;

    private String description;

    private Integer status;

    private List<Long> permissionIds; // 关联的权限ID列表
}
