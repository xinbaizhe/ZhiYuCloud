package com.zhiyu.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 配置管理DTO
 */
public class SysConfigDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "配置项")
    public static class ConfigItem {
        private Long id;
        private String configKey;
        private String configValue;
        private String configType;
        private Long categoryId;
        private String categoryName;
        private String dataType;
        private String description;
        private String validValues;
        private Integer isEncrypted;
        private Integer isDynamic;
        private Integer status;
        private LocalDateTime updateTime;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "配置分类")
    public static class ConfigCategoryDTO {
        private Long id;
        private String categoryKey;
        private String categoryName;
        private String description;
        private Integer sortOrder;
        private List<ConfigItem> configs;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "配置更新请求")
    public static class UpdateConfigRequest {
        private String configKey;
        private String configValue;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "批量更新请求")
    public static class BatchUpdateRequest {
        private List<UpdateConfigRequest> configs;
    }

    @Schema(description = "配置历史记录")
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConfigHistoryDTO {
        private Long id;
        private Long configId;
        private String configKey;
        private String oldValue;
        private String newValue;
        private String changeType;
        private String operator;
        private String operatorIp;
        private LocalDateTime changeTime;
    }
}
