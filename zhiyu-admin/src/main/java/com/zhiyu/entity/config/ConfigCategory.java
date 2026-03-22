package com.zhiyu.entity.config;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 配置分类实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("config_category")
public class ConfigCategory {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 分类键
     */
    private String categoryKey;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 描述
     */
    private String description;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 状态: 0=禁用, 1=启用
     */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
