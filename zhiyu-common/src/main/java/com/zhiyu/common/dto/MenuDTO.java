package com.zhiyu.common.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.util.List;

/**
 * 菜单权限DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuDTO {

    private Long id;

    private String permissionCode;

    private String permissionName;

    private Long parentId;

    private String permissionType;

    private String path;

    private String component;

    private String icon;

    private Integer sortOrder;

    private Integer status;

    private List<MenuDTO> children;
}
