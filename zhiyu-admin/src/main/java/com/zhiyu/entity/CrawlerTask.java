package com.zhiyu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 爬虫任务实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("crawler_task")
public class CrawlerTask {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 爬虫名称
     */
    private String spiderName;

    /**
     * 数据源类型: NEWS/WEIBO/ZHIHU/TIEBA
     */
    private String sourceType;

    /**
     * 爬虫状态: RUNNING/STOPPED/PAUSED/ERROR/OFFLINE
     */
    private String status;

    /**
     * 实例IP
     */
    private String instanceIp;

    /**
     * 最后心跳时间
     */
    private LocalDateTime lastHeartbeat;

    /**
     * 今日采集数量
     */
    private Long todayCount;

    /**
     * 总采集数量
     */
    private Long totalCount;

    /**
     * 今日成功数
     */
    private Long todaySuccess;

    /**
     * 今日失败数
     */
    private Long todayFailed;

    /**
     * 成功率
     */
    private java.math.BigDecimal successRate;

    /**
     * 平均速度(条/分钟)
     */
    private java.math.BigDecimal avgSpeed;

    /**
     * 队列剩余
     */
    private Long queueRemaining;

    /**
     * 错误信息
     */
    private String errorMessage;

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
