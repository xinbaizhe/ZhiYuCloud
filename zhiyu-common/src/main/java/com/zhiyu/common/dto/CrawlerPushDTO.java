package com.zhiyu.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 爬虫推送数据DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "爬虫推送数据")
public class CrawlerPushDTO {

    @Schema(description = "数据源标识")
    private String source;

    @Schema(description = "爬虫名称")
    private String spiderName;

    @Schema(description = "批次号")
    private String batchId;

    @Schema(description = "数据列表")
    private List<CrawlerDataItem> data;

    @Schema(description = "推送时间")
    private LocalDateTime pushTime;

    @Schema(description = "元数据信息")
    private Map<String, Object> metadata;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CrawlerDataItem {
        @Schema(description = "唯一标识ID")
        private String id;

        @Schema(description = "标题")
        private String title;

        @Schema(description = "内容摘要")
        private String summary;

        @Schema(description = "原文URL")
        private String url;

        @Schema(description = "来源网站")
        private String sourceSite;

        @Schema(description = "发布时间")
        private LocalDateTime publishTime;

        @Schema(description = "作者/发布者")
        private String author;

        @Schema(description = "关键词")
        private List<String> keywords;

        @Schema(description = "原始HTML")
        private String rawHtml;

        @Schema(description = "清洗后的正文")
        private String cleanContent;
    }
}
