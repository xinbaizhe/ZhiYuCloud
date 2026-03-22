package com.zhiyu.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 爬虫统计数据DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "爬虫统计数据")
public class CrawlerStatsDTO {

    @Schema(description = "爬虫名称")
    private String spiderName;

    @Schema(description = "今日采集数量")
    private Long todayCount;

    @Schema(description = "总采集数量")
    private Long totalCount;

    @Schema(description = "今日成功数量")
    private Long todaySuccess;

    @Schema(description = "今日失败数量")
    private Long todayFailed;

    @Schema(description = "成功率百分比")
    private Double successRate;

    @Schema(description = "平均采集速度(条/分钟)")
    private Double avgSpeed;

    @Schema(description = "最后采集时间")
    private String lastCrawlTime;

    @Schema(description = "队列剩余数量")
    private Long queueRemaining;
}
