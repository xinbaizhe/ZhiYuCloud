package com.zhiyu.entity.config;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 系统配置实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_config")
public class SysConfig {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 配置键
     */
    private String configKey;

    /**
     * 配置值
     */
    private String configValue;

    /**
     * 配置类型: llm/crawler/alert/system
     */
    private String configType;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 数据类型: string/number/boolean/json
     */
    private String dataType;

    /**
     * 配置描述
     */
    private String description;

    /**
     * 有效值范围 (逗号分隔)
     */
    private String validValues;

    /**
     * 是否加密: 0=否, 1=是
     */
    private Integer isEncrypted;

    /**
     * 是否动态生效: 0=否, 1=是
     */
    private Integer isDynamic;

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
