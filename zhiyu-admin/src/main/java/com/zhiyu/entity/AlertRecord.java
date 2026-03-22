package com.zhiyu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 告警记录实体
 * 存储所有类型的告警信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("alert_record")
public class AlertRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 告警类型: SENTIMENT/CRAWLER/SYSTEM
     */
    private String alertType;

    /**
     * 告警级别: LOW/MEDIUM/HIGH/CRITICAL
     */
    private String alertLevel;

    /**
     * 关联的舆情数据ID
     */
    private String sentimentDataId;

    /**
     * 舆情标题
     */
    private String title;

    /**
     * 舆情来源
     */
    private String source;

    /**
     * 舆情链接
     */
    private String url;

    /**
     * 风险等级
     */
    private String riskLevel;

    /**
     * 风险点描述
     */
    private String riskPoints;

    /**
     * 情感分析结果
     */
    private String sentiment;

    /**
     * 告警内容（完整告警消息）
     */
    private String content;

    /**
     * 通知渠道: DINGTALK/EMAIL/WECHAT/NONE
     */
    private String notifyChannel;

    /**
     * 通知状态: PENDING/SENT/FAILED
     */
    private String notifyStatus;

    /**
     * 通知失败原因
     */
    private String notifyError;

    /**
     * 告警时间
     */
    private LocalDateTime alertTime;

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
