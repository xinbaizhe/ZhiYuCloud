package com.zhiyu.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 爬虫状态DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "爬虫状态信息")
public class CrawlerStatusDTO {

    @Schema(description = "爬虫名称")
    private String spiderName;

    @Schema(description = "爬虫状态: RUNNING/STOPPED/PAUSED/ERROR")
    private String status;

    @Schema(description = "最后心跳时间")
    private LocalDateTime lastHeartbeat;

    @Schema(description = "运行持续时间(秒)")
    private Long runningDuration;

    @Schema(description = "当前采集进度")
    private String progress;

    @Schema(description = "错误信息")
    private String errorMessage;

    @Schema(description = "数据源类型")
    private String sourceType;

    @Schema(description = "实例IP")
    private String instanceIp;
}
