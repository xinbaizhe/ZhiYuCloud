package com.zhiyu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 舆情数据实体 (MySQL)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("sentiment_data")
public class SentimentData {

    @TableId(type = IdType.INPUT)
    private String id;

    /**
     * 唯一标识ID (用于去重)
     */
    private String uniqueId;

    /**
     * 数据来源: WEB/NEWS/WEIBO/ZHIHU/BILIBILI/DOUYIN
     */
    private String source;

    /**
     * 爬虫名称
     */
    private String spiderName;

    /**
     * 标题
     */
    private String title;

    /**
     * 正文内容
     */
    private String content;

    /**
     * 摘要
     */
    private String summary;

    /**
     * 原文URL
     */
    private String url;

    /**
     * 来源网站
     */
    private String sourceSite;

    /**
     * 作者/发布者
     */
    private String author;

    /**
     * 发布时间
     */
    private LocalDateTime publishTime;

    /**
     * 关键词 (逗号分隔)
     */
    private String keywords;

    /**
     * 原始HTML
     */
    private String rawHtml;

    /**
     * 清洗后的正文
     */
    private String cleanContent;

    /**
     * 爬取时间
     */
    private LocalDateTime crawlTime;

    /**
     * 分析时间
     */
    private LocalDateTime analyzeTime;

    /**
     * 情感分析结果: POSITIVE/NEGATIVE/NEUTRAL
     */
    private String sentiment;

    /**
     * 情感强度 (0-1)
     */
    private BigDecimal sentimentScore;

    /**
     * 风险等级: LOW/MEDIUM/HIGH
     */
    private String riskLevel;

    /**
     * 风险点描述
     */
    private String riskPoints;

    /**
     * 主题标签
     */
    private String topics;

    /**
     * 热度值
     */
    private Long hotValue;

    /**
     * 数据状态: PENDING/ANALYZING/COMPLETED/FAILED
     */
    private String status;

    /**
     * 原始数据JSON
     */
    private String rawData;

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
