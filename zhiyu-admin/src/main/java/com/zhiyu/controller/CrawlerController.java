package com.zhiyu.controller;

import com.zhiyu.common.result.Result;
import com.zhiyu.common.dto.CrawlerPushDTO;
import com.zhiyu.common.dto.CrawlerStatsDTO;
import com.zhiyu.common.dto.CrawlerStatusDTO;
import com.zhiyu.service.CrawlerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 爬虫调度管理接口
 * 提供爬虫的启动、停止、状态查询、数据接收等功能
 */
@Slf4j
@RestController
@RequestMapping("/api/crawler")
@RequiredArgsConstructor
@Tag(name = "爬虫管理", description = "爬虫调度与监控接口")
public class CrawlerController {

    private final CrawlerService crawlerService;

    @PostMapping("/start/{spiderName}")
    @Operation(summary = "启动爬虫", description = "根据爬虫名称启动对应的爬虫任务")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public Result<String> startSpider(
            @Parameter(description = "爬虫名称") @PathVariable String spiderName) {
        log.info("启动爬虫: {}", spiderName);
        crawlerService.startSpider(spiderName);
        return Result.success("爬虫启动成功");
    }

    @PostMapping("/stop/{spiderName}")
    @Operation(summary = "停止爬虫", description = "根据爬虫名称停止对应的爬虫任务")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public Result<String> stopSpider(
            @Parameter(description = "爬虫名称") @PathVariable String spiderName) {
        log.info("停止爬虫: {}", spiderName);
        crawlerService.stopSpider(spiderName);
        return Result.success("爬虫停止成功");
    }

    @GetMapping("/status/{spiderName}")
    @Operation(summary = "查询爬虫状态", description = "获取指定爬虫的运行状态")
    public Result<CrawlerStatusDTO> getSpiderStatus(
            @Parameter(description = "爬虫名称") @PathVariable String spiderName) {
        CrawlerStatusDTO status = crawlerService.getSpiderStatus(spiderName);
        return Result.success(status);
    }

    @GetMapping("/stats/{spiderName}")
    @Operation(summary = "查询爬虫统计", description = "获取指定爬虫的采集统计数据")
    public Result<CrawlerStatsDTO> getSpiderStats(
            @Parameter(description = "爬虫名称") @PathVariable String spiderName) {
        CrawlerStatsDTO stats = crawlerService.getSpiderStats(spiderName);
        return Result.success(stats);
    }

    @GetMapping("/list")
    @Operation(summary = "查询所有爬虫", description = "获取所有爬虫的状态列表")
    public Result<List<CrawlerStatusDTO>> getAllSpiders() {
        List<CrawlerStatusDTO> spiders = crawlerService.getAllSpiders();
        return Result.success(spiders);
    }

    @PostMapping("/push")
    @Operation(summary = "接收爬虫数据", description = "爬虫推送采集数据的接口")
    public Result<String> pushData(@RequestBody CrawlerPushDTO pushDTO) {
        log.debug("接收爬虫数据: source={}, count={}", pushDTO.getSource(),
                pushDTO.getData() != null ? pushDTO.getData().size() : 0);

        // 数据校验
        if (pushDTO.getData() == null || pushDTO.getData().isEmpty()) {
            return Result.success("无数据需要处理");
        }

        // 限制单次推送数量，防止内存溢出
        if (pushDTO.getData().size() > 100) {
            log.warn("单次推送数据量过大: {}, 已限制为100条", pushDTO.getData().size());
            pushDTO.getData().subList(100, pushDTO.getData().size()).clear();
        }

        crawlerService.processPushData(pushDTO);
        return Result.success("数据接收成功");
    }

    @PostMapping("/heartbeat/{spiderName}")
    @Operation(summary = "爬虫心跳", description = "爬虫定期发送心跳以表示存活")
    public Result<String> heartbeat(
            @Parameter(description = "爬虫名称") @PathVariable String spiderName,
            @RequestBody(required = false) java.util.Map<String, Object> heartbeatData) {
        crawlerService.updateHeartbeat(spiderName, heartbeatData);
        return Result.success("心跳更新成功");
    }
}
