package com.zhiyu.controller;

import com.zhiyu.common.result.Result;
import com.zhiyu.entity.Report;
import com.zhiyu.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 报告管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
@Tag(name = "报告管理", description = "报告生成、查询、下载")
public class ReportController {

    private final ReportService reportService;

    @PostMapping("/generate")
    @Operation(summary = "生成报告", description = "根据条件生成舆情分析报告")
    public Result<Map<String, Object>> generateReport(@RequestBody Map<String, Object> params) {
        String type = (String) params.get("type");
        String format = (String) params.getOrDefault("format", "EXCEL");
        String keywords = (String) params.get("keywords");
        String sources = (String) params.get("sources");
        String startDateStr = (String) params.get("startDate");
        String endDateStr = (String) params.get("endDate");

        LocalDateTime startDate = startDateStr != null ?
                LocalDateTime.parse(startDateStr + " 00:00:00") : null;
        LocalDateTime endDate = endDateStr != null ?
                LocalDateTime.parse(endDateStr + " 23:59:59") : null;

        Long reportId = reportService.generateReport(type, format, keywords, sources, startDate, endDate);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", reportId);
        result.put("message", "报告生成任务已提交");

        return Result.success(result);
    }

    @GetMapping("/list")
    @Operation(summary = "获取报告列表", description = "分页获取报告列表")
    public Result<Map<String, Object>> getReportList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {

        List<Report> reports = reportService.getReportList(page, size);

        List<Map<String, Object>> list = reports.stream().map(r -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", r.getId());
            item.put("title", r.getTitle());
            item.put("type", r.getType());
            item.put("format", r.getFormat());
            item.put("status", r.getStatus());
            item.put("fileSize", r.getFileSize());
            item.put("keywords", r.getKeywords());
            item.put("sources", r.getSources());
            item.put("startDate", r.getStartDate() != null ? r.getStartDate().toString().substring(0, 10) : "");
            item.put("endDate", r.getEndDate() != null ? r.getEndDate().toString().substring(0, 10) : "");
            item.put("creator", r.getCreator());
            item.put("createTime", r.getCreateTime() != null ? r.getCreateTime().toString().substring(0, 19) : "");
            item.put("typeText", getTypeText(r.getType()));
            return item;
        }).toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", list);
        result.put("total", list.size());
        result.put("page", page);
        result.put("size", size);

        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取报告详情", description = "根据ID获取报告详情")
    public Result<Map<String, Object>> getReportById(@PathVariable Long id) {
        Report report = reportService.getReportById(id);
        if (report == null) {
            return Result.fail(404, "报告不存在");
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", report.getId());
        result.put("title", report.getTitle());
        result.put("type", report.getType());
        result.put("format", report.getFormat());
        result.put("status", report.getStatus());
        result.put("filePath", report.getFilePath());
        result.put("fileSize", report.getFileSize());
        result.put("keywords", report.getKeywords());
        result.put("sources", report.getSources());
        result.put("errorMessage", report.getErrorMessage());
        result.put("creator", report.getCreator());
        result.put("createTime", report.getCreateTime());
        result.put("updateTime", report.getUpdateTime());

        return Result.success(result);
    }

    @GetMapping("/download/{id}")
    @Operation(summary = "下载报告", description = "下载报告文件")
    public Result<Map<String, Object>> downloadReport(@PathVariable Long id) {
        try {
            String filePath = reportService.downloadReport(id);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("filePath", filePath);
            result.put("message", "获取下载路径成功");

            return Result.success(result);
        } catch (Exception e) {
            log.error("下载报告失败: id={}", id, e);
            return Result.fail(400, e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除报告", description = "根据ID删除报告")
    public Result<Void> deleteReport(@PathVariable Long id) {
        reportService.deleteReport(id);
        return Result.success("删除成功");
    }

    @GetMapping("/stats")
    @Operation(summary = "获取报告统计", description = "获取报告统计数据")
    public Result<Map<String, Object>> getReportStats() {
        Map<String, Object> stats = reportService.getReportStats();
        return Result.success(stats);
    }

    private String getTypeText(String type) {
        if (type == null) return "未知";
        return switch (type.toUpperCase()) {
            case "DAILY" -> "日报";
            case "WEEKLY" -> "周报";
            case "MONTHLY" -> "月报";
            case "TOPIC" -> "专题";
            default -> type;
        };
    }
}