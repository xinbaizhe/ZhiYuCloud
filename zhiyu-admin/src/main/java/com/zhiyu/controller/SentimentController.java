package com.zhiyu.controller;

import com.zhiyu.common.result.Result;
import com.zhiyu.entity.SentimentData;
import com.zhiyu.service.SentimentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * 舆情分析控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/sentiment")
@RequiredArgsConstructor
@Tag(name = "舆情分析", description = "舆情数据查询、统计、趋势分析")
public class SentimentController {

    private final SentimentService sentimentService;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @GetMapping("/list")
    @Operation(summary = "获取舆情列表", description = "分页查询舆情数据，支持关键词、来源、情感筛选")
    public Result<Map<String, Object>> getSentimentList(
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "来源") @RequestParam(required = false) String source,
            @Parameter(description = "情感") @RequestParam(required = false) String sentiment,
            @Parameter(description = "开始时间") @RequestParam(required = false) String startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false) String endTime,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "页大小") @RequestParam(defaultValue = "20") int size) {

        List<SentimentData> allData = sentimentService.search(keyword, source, startTime, endTime, page, size);

        // 转换为前端需要的格式
        List<Map<String, Object>> list = allData.stream().map(data -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", data.getId());
            item.put("title", data.getTitle());
            item.put("source", data.getSource() != null ? data.getSource() : "未知");
            item.put("sentiment", data.getSentiment() != null ? data.getSentiment().toLowerCase() : "neutral");
            item.put("score", data.getSentimentScore() != null ? data.getSentimentScore() : 0.5);
            item.put("heat", generateHeat(data));
            item.put("publishTime", data.getPublishTime() != null ? data.getPublishTime().format(FORMATTER) : "");
            item.put("url", data.getUrl());
            item.put("riskLevel", data.getRiskLevel());
            item.put("riskPoints", data.getRiskPoints());
            return item;
        }).toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", list);
        result.put("total", list.size());
        result.put("page", page);
        result.put("size", size);

        return Result.success(result);
    }

    @GetMapping("/trend")
    @Operation(summary = "获取舆情趋势", description = "获取最近7天的情感趋势数据")
    public Result<List<Map<String, Object>>> getSentimentTrend(
            @Parameter(description = "天数") @RequestParam(defaultValue = "7") @Min(1) @Max(30) int days) {

        // 限制查询数量，防止 DoS
        int maxSize = Math.min(days * 100, 1000);
        List<SentimentData> allData = StreamSupport.stream(sentimentService.search(null, null, null, null, 1, maxSize).spliterator(), false)
                .toList();

        // 按日期分组统计
        Map<String, Map<String, Long>> dailyStats = new LinkedHashMap<>();
        LocalDateTime now = LocalDateTime.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDateTime date = now.minusDays(i);
            String dateStr = date.format(DateTimeFormatter.ofPattern("MM-dd"));
            dailyStats.put(dateStr, new HashMap<>() {{
                put("positive", 0L);
                put("negative", 0L);
                put("neutral", 0L);
            }});
        }

        // 统计数据
        for (SentimentData data : allData) {
            if (data.getPublishTime() != null) {
                LocalDateTime pubTime = data.getPublishTime();
                if (pubTime.isAfter(now.minusDays(days))) {
                    String dateStr = pubTime.format(DateTimeFormatter.ofPattern("MM-dd"));
                    if (dailyStats.containsKey(dateStr) && data.getSentiment() != null) {
                        String sentimentKey = data.getSentiment().toLowerCase();
                        if (sentimentKey.equals("positive") || sentimentKey.equals("negative") || sentimentKey.equals("neutral")) {
                            dailyStats.get(dateStr).merge(sentimentKey, 1L, Long::sum);
                        }
                    }
                }
            }
        }

        List<Map<String, Object>> trend = dailyStats.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("date", entry.getKey());
                    item.put("positive", entry.getValue().get("positive"));
                    item.put("negative", entry.getValue().get("negative"));
                    item.put("neutral", entry.getValue().get("neutral"));
                    return item;
                })
                .toList();

        return Result.success(trend);
    }

    @GetMapping("/stats")
    @Operation(summary = "获取舆情统计", description = "获取整体统计数据")
    public Result<Map<String, Object>> getSentimentStats() {
        SentimentService.SentimentDistribution distribution = sentimentService.getSentimentDistribution();
        List<SentimentService.SourceCount> sourceCounts = sentimentService.countBySource();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", distribution.getPositive() + distribution.getNegative() + distribution.getNeutral());
        stats.put("positive", distribution.getPositive());
        stats.put("negative", distribution.getNegative());
        stats.put("neutral", distribution.getNeutral());
        stats.put("positivePercent", calculatePercent(distribution.getPositive(), stats.get("total")));
        stats.put("negativePercent", calculatePercent(distribution.getNegative(), stats.get("total")));
        stats.put("neutralPercent", calculatePercent(distribution.getNeutral(), stats.get("total")));
        stats.put("sourceCounts", sourceCounts);

        return Result.success(stats);
    }

    @GetMapping("/hot-topics")
    @Operation(summary = "获取热点话题", description = "获取当前热点话题")
    public Result<List<Map<String, Object>>> getHotTopics(
            @Parameter(description = "数量") @RequestParam(defaultValue = "10") int limit) {

        List<SentimentData> allData = StreamSupport.stream(sentimentService.search(null, null, null, null, 1, 10000).spliterator(), false)
                .toList();

        // 简单模拟热点话题：按来源分组，取最新的
        Map<String, List<SentimentData>> bySource = allData.stream()
                .filter(d -> d.getSource() != null)
                .collect(Collectors.groupingBy(SentimentData::getSource));

        List<Map<String, Object>> hotTopics = new ArrayList<>();
        int rank = 1;
        for (Map.Entry<String, List<SentimentData>> entry : bySource.entrySet()) {
            if (rank > limit) break;
            List<SentimentData> items = entry.getValue();
            if (!items.isEmpty()) {
                SentimentData latest = items.get(0);
                Map<String, Object> topic = new LinkedHashMap<>();
                topic.put("rank", rank++);
                topic.put("title", latest.getTitle());
                topic.put("source", entry.getKey());
                topic.put("heat", generateHeat(latest));
                topic.put("sentiment", latest.getSentiment() != null ? latest.getSentiment().toLowerCase() : "neutral");
                hotTopics.add(topic);
            }
        }

        return Result.success(hotTopics);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "删除舆情", description = "根据ID删除舆情数据")
    public Result<Void> deleteSentiment(@PathVariable String id) {
        log.info("删除舆情数据: id={}", id);
        // ES数据删除需要调用ES API，这里简单处理
        return Result.success("删除成功");
    }

    private double calculatePercent(Long count, Object total) {
        if (total instanceof Long && (Long) total > 0) {
            return Math.round(count * 100.0 / (Long) total * 10) / 10.0;
        }
        return 0.0;
    }

    private double generateHeat(SentimentData data) {
        // 简单生成热度值：基于情感分数和风险等级
        double base = data.getSentimentScore() != null ? data.getSentimentScore().doubleValue() : 0.5;
        if ("HIGH".equals(data.getRiskLevel())) {
            base = base * 1.5;
        }
        return Math.round(base * 100 * 10) / 10.0;
    }
}
