package com.zhiyu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.time.LocalDateTime;

/**
 * 舆情数据实体 (ES索引)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("sentiment_data")
@Document(indexName = "sentiment_data")
public class SentimentData {

    @Id
    private String id;

    /**
     * 唯一标识ID (用于去重)
     */
    @Field(type = FieldType.Keyword)
    private String uniqueId;

    /**
     * 数据来源: NEWS/WEIBO/ZHIHU/TIEBA
     */
    @Field(type = FieldType.Keyword)
    private String source;

    /**
     * 爬虫名称
     */
    @Field(type = FieldType.Keyword)
    private String spiderName;

    /**
     * 标题
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String title;

    /**
     * 内容摘要
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String content;

    /**
     * 原文URL
     */
    @Field(type = FieldType.Keyword)
    private String url;

    /**
     * 来源网站
     */
    @Field(type = FieldType.Keyword)
    private String sourceSite;

    /**
     * 发布时间
     */
    @Field(type = FieldType.Date)
    private LocalDateTime publishTime;

    /**
     * 作者/发布者
     */
    @Field(type = FieldType.Keyword)
    private String author;

    /**
     * 关键词 (逗号分隔)
     */
    @Field(type = FieldType.Keyword)
    private String keywords;

    /**
     * 原始HTML
     */
    @Field(type = FieldType.Text)
    private String rawHtml;

    /**
     * 清洗后的正文
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String cleanContent;

    /**
     * 爬取时间
     */
    @Field(type = FieldType.Date)
    private LocalDateTime crawlTime;

    /**
     * 分析时间
     */
    @Field(type = FieldType.Date)
    private LocalDateTime analyzeTime;

    /**
     * 情感分析结果: POSITIVE/NEGATIVE/NEUTRAL
     */
    @Field(type = FieldType.Keyword)
    private String sentiment;

    /**
     * 情感强度 (0-1)
     */
    @Field(type = FieldType.Double)
    private Double sentimentScore;

    /**
     * 风险等级: LOW/MEDIUM/HIGH
     */
    @Field(type = FieldType.Keyword)
    private String riskLevel;

    /**
     * 风险点描述
     */
    @Field(type = FieldType.Text)
    private String riskPoints;

    /**
     * 主题标签
     */
    @Field(type = FieldType.Keyword)
    private String topics;

    /**
     * 数据状态: PENDING/ANALYZING/COMPLETED/FAILED
     */
    @Field(type = FieldType.Keyword)
    private String status;

    /**
     * 逻辑删除: 0=未删除, 1=已删除
     */
    @TableLogic
    private Integer deleted;
}
