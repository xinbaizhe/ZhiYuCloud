package com.zhiyu.controller.config;

import com.zhiyu.common.dto.SysConfigDTO;
import com.zhiyu.common.result.Result;
import com.zhiyu.service.config.ConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 系统配置管理接口
 */
@Slf4j
@RestController
@RequestMapping("/api/config")
@RequiredArgsConstructor
@Tag(name = "系统配置", description = "配置管理接口")
public class SysConfigController {

    private final ConfigService configService;

    @GetMapping("/all")
    @Operation(summary = "获取所有配置", description = "按分类分组获取所有配置")
    public Result<List<SysConfigDTO.ConfigCategoryDTO>> getAllConfigs() {
        return Result.success(configService.getAllConfigsGrouped());
    }

    @GetMapping("/type/{configType}")
    @Operation(summary = "根据类型获取配置", description = "获取指定类型的配置列表")
    public Result<List<SysConfigDTO.ConfigItem>> getConfigsByType(
            @Parameter(description = "配置类型") @PathVariable String configType) {
        return Result.success(configService.getConfigsByType(configType));
    }

    @GetMapping("/{configKey}")
    @Operation(summary = "获取单个配置", description = "根据配置键获取配置值")
    public Result<String> getConfigValue(
            @Parameter(description = "配置键") @PathVariable String configKey) {
        String value = configService.getConfigValue(configKey);
        return Result.success(value);
    }

    @GetMapping("/prefix/{prefix}")
    @Operation(summary = "根据前缀获取配置", description = "获取所有以指定前缀开头的配置")
    public Result<Map<String, String>> getConfigsByPrefix(
            @Parameter(description = "配置键前缀") @PathVariable String prefix) {
        return Result.success(configService.getConfigsByPrefix(prefix));
    }

    @PutMapping
    @Operation(summary = "更新单个配置", description = "更新配置值，支持动态生效")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public Result<Void> updateConfig(@RequestBody SysConfigDTO.UpdateConfigRequest request) {
        configService.updateConfig(request.getConfigKey(), request.getConfigValue());
        return Result.success("配置更新成功");
    }

    @PutMapping("/batch")
    @Operation(summary = "批量更新配置", description = "批量更新多个配置")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public Result<Void> batchUpdateConfigs(@RequestBody SysConfigDTO.BatchUpdateRequest request) {
        configService.batchUpdateConfigs(request.getConfigs());
        return Result.success("批量更新成功");
    }

    @GetMapping("/history/{configKey}")
    @Operation(summary = "获取配置变更历史", description = "获取指定配置的变更记录")
    public Result<List<SysConfigDTO.ConfigHistoryDTO>> getConfigHistory(
            @Parameter(description = "配置键") @PathVariable String configKey,
            @Parameter(description = "返回条数") @RequestParam(defaultValue = "20") int limit) {
        return Result.success(configService.getConfigHistory(configKey, limit));
    }

    @PostMapping("/refresh")
    @Operation(summary = "刷新配置缓存", description = "从数据库重新加载所有配置到缓存")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public Result<Void> refreshCache() {
        configService.refreshConfigCache();
        return Result.success("缓存刷新成功");
    }
}
