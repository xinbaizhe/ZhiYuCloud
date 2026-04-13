package com.zhiyu.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhiyu.common.result.Result;
import com.zhiyu.entity.OperationLog;
import com.zhiyu.mapper.OperationLogMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 操作日志控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/logs")
@RequiredArgsConstructor
@Tag(name = "操作日志", description = "操作日志查询")
public class OperationLogController {

    private final OperationLogMapper operationLogMapper;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @GetMapping("/operations")
    @Operation(summary = "获取操作日志列表", description = "支持分页和筛选")
    public Result<Map<String, Object>> getOperationLogs(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "页大小") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "用户名") @RequestParam(required = false) String username,
            @Parameter(description = "操作类型") @RequestParam(required = false) String operation,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "开始日期") @RequestParam(required = false) String startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) String endDate) {

        LambdaQueryWrapper<OperationLog> queryWrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(username)) {
            queryWrapper.like(OperationLog::getUsername, username);
        }
        if (StringUtils.hasText(operation)) {
            queryWrapper.like(OperationLog::getOperation, operation);
        }
        if (status != null) {
            queryWrapper.eq(OperationLog::getStatus, status);
        }
        if (StringUtils.hasText(startDate)) {
            queryWrapper.ge(OperationLog::getCreateTime, LocalDate.parse(startDate).atStartOfDay());
        }
        if (StringUtils.hasText(endDate)) {
            queryWrapper.le(OperationLog::getCreateTime, LocalDate.parse(endDate).atTime(23, 59, 59));
        }

        queryWrapper.orderByDesc(OperationLog::getCreateTime);

        IPage<OperationLog> pageResult = operationLogMapper.selectPage(new Page<>(page, size), queryWrapper);

        List<Map<String, Object>> records = pageResult.getRecords().stream().map(log -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", log.getId());
            item.put("userId", log.getUserId());
            item.put("username", log.getUsername());
            item.put("operation", log.getOperation());
            item.put("method", log.getMethod());
            item.put("requestUrl", log.getRequestUrl());
            item.put("requestMethod", log.getRequestMethod());
            item.put("ip", log.getIp());
            item.put("ipLocation", log.getIpLocation());
            item.put("costTime", log.getCostTime());
            item.put("status", log.getStatus());
            item.put("errorMessage", log.getErrorMessage());
            item.put("createTime", log.getCreateTime() != null ? log.getCreateTime().format(FORMATTER) : null);
            return item;
        }).toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("records", records);
        result.put("total", pageResult.getTotal());
        result.put("page", pageResult.getCurrent());
        result.put("size", pageResult.getSize());
        result.put("pages", pageResult.getPages());

        return Result.success(result);
    }

    @GetMapping("/operations/{id}")
    @Operation(summary = "获取操作日志详情")
    public Result<Map<String, Object>> getOperationLogById(
            @Parameter(description = "日志ID") @PathVariable Long id) {
        OperationLog log = operationLogMapper.selectById(id);
        if (log == null) {
            return Result.fail(404, "日志不存在");
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", log.getId());
        result.put("userId", log.getUserId());
        result.put("username", log.getUsername());
        result.put("operation", log.getOperation());
        result.put("method", log.getMethod());
        result.put("requestUrl", log.getRequestUrl());
        result.put("requestMethod", log.getRequestMethod());
        result.put("requestParams", log.getRequestParams());
        result.put("requestBody", log.getRequestBody());
        result.put("responseStatus", log.getResponseStatus());
        result.put("responseResult", log.getResponseResult());
        result.put("ip", log.getIp());
        result.put("ipLocation", log.getIpLocation());
        result.put("userAgent", log.getUserAgent());
        result.put("costTime", log.getCostTime());
        result.put("status", log.getStatus());
        result.put("errorMessage", log.getErrorMessage());
        result.put("createTime", log.getCreateTime() != null ? log.getCreateTime().format(FORMATTER) : null);

        return Result.success(result);
    }

    @GetMapping("/stats")
    @Operation(summary = "获取操作日志统计")
    public Result<Map<String, Object>> getOperationStats() {
        Long total = operationLogMapper.selectCount(null);
        Long normalCount = operationLogMapper.selectCount(
                new LambdaQueryWrapper<OperationLog>().eq(OperationLog::getStatus, 1));
        Long errorCount = operationLogMapper.selectCount(
                new LambdaQueryWrapper<OperationLog>().eq(OperationLog::getStatus, 0));

        // 获取今日数据
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(23, 59, 59);
        Long todayCount = operationLogMapper.selectCount(
                new LambdaQueryWrapper<OperationLog>()
                        .ge(OperationLog::getCreateTime, todayStart)
                        .le(OperationLog::getCreateTime, todayEnd));

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", total);
        stats.put("normalCount", normalCount);
        stats.put("errorCount", errorCount);
        stats.put("todayCount", todayCount);

        return Result.success(stats);
    }

    @DeleteMapping("/operations/clean")
    @Operation(summary = "清理旧日志", description = "清理指定天数之前的日志")
    public Result<Void> cleanOldLogs(
            @Parameter(description = "保留天数") @RequestParam(defaultValue = "30") int keepDays) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(keepDays);
        int deleted = operationLogMapper.delete(
                new LambdaQueryWrapper<OperationLog>()
                        .lt(OperationLog::getCreateTime, cutoffDate));
        log.info("清理了 {} 条 {} 天前的操作日志", deleted, keepDays);
        return Result.success("清理了 " + deleted + " 条日志");
    }
}
