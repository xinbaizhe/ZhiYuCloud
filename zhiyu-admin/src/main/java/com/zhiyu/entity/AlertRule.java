package com.zhiyu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 告警规则实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("alert_rule")
public class AlertRule {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 规则名称
     */
    private String name;

    /**
     * 规则类型: negative_threshold/keyword/data_anomaly/crawl_error
     */
    private String type;

    /**
     * 告警级别: LOW/MEDIUM/HIGH
     */
    private String level;

    /**
     * 规则条件描述
     */
    private String condition;

    /**
     * 通知渠道: email,dingtalk,wecom (逗号分隔)
     */
    private String channels;

    /**
     * 是否启用
     */
    private Boolean enabled;

    /**
     * 触发次数
     */
    private Integer triggerCount;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除: 0=未删除, 1=已删除
     */
    @TableLogic
    private Integer deleted;
}
