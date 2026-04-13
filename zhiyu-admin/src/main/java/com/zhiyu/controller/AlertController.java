package com.zhiyu.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyu.common.result.Result;
import com.zhiyu.entity.AlertRecord;
import com.zhiyu.entity.AlertRule;
import com.zhiyu.mapper.AlertRecordMapper;
import com.zhiyu.mapper.AlertRuleMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 告警管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/alert")
@RequiredArgsConstructor
@Tag(name = "告警管理", description = "告警规则管理、告警历史查询")
public class AlertController {

    private final AlertRuleMapper alertRuleMapper;
    private final AlertRecordMapper alertRecordMapper;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @GetMapping("/rules")
    @Operation(summary = "获取告警规则列表")
    public Result<List<Map<String, Object>>> getAlertRules() {
        List<AlertRule> rules = alertRuleMapper.selectList(new LambdaQueryWrapper<AlertRule>()
                .orderByDesc(AlertRule::getCreateTime));

        List<Map<String, Object>> result = rules.stream().map(rule -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", rule.getId());
            item.put("name", rule.getName());
            item.put("type", rule.getType());
            item.put("level", rule.getLevel() != null ? rule.getLevel().toLowerCase() : "medium");
            item.put("condition", rule.getCondition());
            item.put("channels", rule.getChannels());
            item.put("enabled", rule.getEnabled());
            item.put("triggerCount", rule.getTriggerCount() != null ? rule.getTriggerCount() : 0);
            item.put("levelText", getLevelText(rule.getLevel()));
            return item;
        }).toList();

        return Result.success(result);
    }

    @PostMapping("/rules")
    @Operation(summary = "创建告警规则")
    public Result<Void> createAlertRule(@RequestBody Map<String, Object> ruleData) {
        AlertRule rule = AlertRule.builder()
                .name((String) ruleData.get("name"))
                .type((String) ruleData.get("type"))
                .level(parseLevel((String) ruleData.get("level")))
                .condition(buildCondition((String) ruleData.get("type")))
                .channels(String.join(",", (List<String>) ruleData.get("channels")))
                .enabled(true)
                .triggerCount(0)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        alertRuleMapper.insert(rule);
        return Result.success("创建成功");
    }

    @PutMapping("/rules/{id}")
    @Operation(summary = "更新告警规则")
    public Result<Void> updateAlertRule(@PathVariable Long id, @RequestBody Map<String, Object> ruleData) {
        AlertRule rule = alertRuleMapper.selectById(id);
        if (rule == null) {
            return Result.fail(404, "规则不存在");
        }

        if (ruleData.containsKey("name")) rule.setName((String) ruleData.get("name"));
        if (ruleData.containsKey("type")) {
            rule.setType((String) ruleData.get("type"));
            rule.setCondition(buildCondition((String) ruleData.get("type")));
        }
        if (ruleData.containsKey("level")) rule.setLevel(parseLevel((String) ruleData.get("level")));
        if (ruleData.containsKey("channels")) {
            rule.setChannels(String.join(",", (List<String>) ruleData.get("channels")));
        }
        if (ruleData.containsKey("enabled")) rule.setEnabled((Boolean) ruleData.get("enabled"));
        rule.setUpdateTime(LocalDateTime.now());

        alertRuleMapper.updateById(rule);
        return Result.success("更新成功");
    }

    @DeleteMapping("/rules/{id}")
    @Operation(summary = "删除告警规则")
    public Result<Void> deleteAlertRule(@PathVariable Long id) {
        alertRuleMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @GetMapping("/history")
    @Operation(summary = "获取告警历史")
    public Result<Map<String, Object>> getAlertHistory(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "页大小") @RequestParam(defaultValue = "20") int size) {

        List<AlertRecord> records = alertRecordMapper.selectList(new LambdaQueryWrapper<AlertRecord>()
                .orderByDesc(AlertRecord::getAlertTime)
                .last("LIMIT " + size));

        List<Map<String, Object>> history = records.stream().map(record -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", record.getId());
            item.put("time", record.getAlertTime() != null ? record.getAlertTime().format(FORMATTER) : "");
            item.put("rule", record.getTitle());
            item.put("content", record.getContent());
            item.put("channel", parseChannel(record.getNotifyChannel()));
            item.put("status", parseNotifyStatus(record.getNotifyStatus()));
            item.put("statusText", getStatusText(record.getNotifyStatus()));
            item.put("alertType", record.getAlertType());
            item.put("alertLevel", record.getAlertLevel());
            return item;
        }).toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", history);
        result.put("total", history.size());
        result.put("page", page);
        result.put("size", size);

        return Result.success(result);
    }

    @GetMapping("/stats")
    @Operation(summary = "获取告警统计")
    public Result<Map<String, Object>> getAlertStats() {
        List<AlertRecord> allRecords = alertRecordMapper.selectList(null);

        long total = allRecords.size();
        long pending = allRecords.stream().filter(r -> "PENDING".equals(r.getNotifyStatus())).count();
        long sent = allRecords.stream().filter(r -> "SENT".equals(r.getNotifyStatus())).count();
        long failed = allRecords.stream().filter(r -> "FAILED".equals(r.getNotifyStatus())).count();

        long sentimentAlert = allRecords.stream().filter(r -> "SENTIMENT".equals(r.getAlertType())).count();
        long crawlerAlert = allRecords.stream().filter(r -> "CRAWLER".equals(r.getAlertType())).count();
        long systemAlert = allRecords.stream().filter(r -> "SYSTEM".equals(r.getAlertType())).count();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", total);
        stats.put("pending", pending);
        stats.put("sent", sent);
        stats.put("failed", failed);
        stats.put("sentimentAlert", sentimentAlert);
        stats.put("crawlerAlert", crawlerAlert);
        stats.put("systemAlert", systemAlert);

        return Result.success(stats);
    }

    private String getLevelText(String level) {
        if (level == null) return "中";
        return switch (level.toUpperCase()) {
            case "HIGH" -> "高";
            case "LOW" -> "低";
            default -> "中";
        };
    }

    private String parseLevel(String level) {
        if (level == null) return "MEDIUM";
        return switch (level.toLowerCase()) {
            case "high" -> "HIGH";
            case "low" -> "LOW";
            default -> "MEDIUM";
        };
    }

    private String buildCondition(String type) {
        if (type == null) return "未知条件";
        return switch (type) {
            case "negative_threshold" -> "负面情感占比 > 30%";
            case "keyword" -> "命中敏感关键词";
            case "data_anomaly" -> "数据量异常";
            case "crawl_error" -> "采集失败";
            default -> type;
        };
    }

    private String parseChannel(String channel) {
        if (channel == null) return "未知";
        if (channel.contains("DINGTALK")) return "钉钉";
        if (channel.contains("EMAIL")) return "邮件";
        if (channel.contains("WECHAT")) return "企业微信";
        return channel;
    }

    private String parseNotifyStatus(String status) {
        if (status == null) return "pending";
        return switch (status) {
            case "SENT" -> "resolved";
            case "FAILED" -> "failed";
            default -> "pending";
        };
    }

    private String getStatusText(String status) {
        if (status == null) return "待处理";
        return switch (status) {
            case "SENT" -> "已处理";
            case "FAILED" -> "失败";
            default -> "待处理";
        };
    }
}
