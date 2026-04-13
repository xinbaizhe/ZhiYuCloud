package com.zhiyu.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 数据库表初始化器 - 应用启动时检查并创建表
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TableInitializer implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) {
        log.info("========== 开始检查数据库表 ==========");
        createTableIfNotExists("sentiment_data", getSentimentDataDDL());
        createTableIfNotExists("alert_rule", getAlertRuleDDL());
        createTableIfNotExists("crawler_task", getCrawlerTaskDDL());
        createTableIfNotExists("sys_operation_log", getOperationLogDDL());
        createTableIfNotExists("sys_audit_log", getAuditLogDDL());
        log.info("========== 表检查完成 ==========");
    }

    private void createTableIfNotExists(String tableName, String ddl) {
        try {
            // 检查表是否存在
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = ?",
                Integer.class, tableName);

            if (count != null && count > 0) {
                log.info("表 {} 已存在，跳过创建", tableName);
            } else {
                jdbcTemplate.execute(ddl);
                log.info("表 {} 创建成功", tableName);
            }
        } catch (Exception e) {
            log.error("创建表 {} 失败: {}", tableName, e.getMessage());
        }
    }

    private String getSentimentDataDDL() {
        return """
            CREATE TABLE `sentiment_data` (
                `id` VARCHAR(64) NOT NULL,
                `unique_id` VARCHAR(64) DEFAULT NULL,
                `source` VARCHAR(32) DEFAULT 'WEB',
                `spider_name` VARCHAR(64) DEFAULT NULL,
                `title` VARCHAR(512) DEFAULT NULL,
                `content` TEXT,
                `summary` VARCHAR(1024) DEFAULT NULL,
                `url` VARCHAR(1024) DEFAULT NULL,
                `source_site` VARCHAR(128) DEFAULT NULL,
                `author` VARCHAR(128) DEFAULT NULL,
                `publish_time` DATETIME DEFAULT NULL,
                `keywords` VARCHAR(512) DEFAULT NULL,
                `raw_html` TEXT,
                `clean_content` TEXT,
                `crawl_time` DATETIME DEFAULT NULL,
                `analyze_time` DATETIME DEFAULT NULL,
                `sentiment` VARCHAR(32) DEFAULT NULL,
                `sentiment_score` DECIMAL(5,4) DEFAULT NULL,
                `risk_level` VARCHAR(16) DEFAULT NULL,
                `risk_points` TEXT,
                `topics` VARCHAR(512) DEFAULT NULL,
                `hot_value` BIGINT DEFAULT 0,
                `status` VARCHAR(32) DEFAULT 'PENDING',
                `raw_data` TEXT,
                `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
                `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                `deleted` TINYINT DEFAULT 0,
                PRIMARY KEY (`id`),
                UNIQUE KEY `uk_unique_id` (`unique_id`),
                KEY `idx_source` (`source`),
                KEY `idx_spider_name` (`spider_name`),
                KEY `idx_publish_time` (`publish_time`),
                KEY `idx_status` (`status`),
                KEY `idx_sentiment` (`sentiment`),
                KEY `idx_risk_level` (`risk_level`),
                KEY `idx_hot_value` (`hot_value`),
                KEY `idx_crawl_time` (`crawl_time`)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='舆情数据表'
            """;
    }

    private String getAlertRuleDDL() {
        return """
            CREATE TABLE `alert_rule` (
                `id` BIGINT NOT NULL AUTO_INCREMENT,
                `name` VARCHAR(128) NOT NULL,
                `type` VARCHAR(64) DEFAULT NULL,
                `level` VARCHAR(16) DEFAULT 'MEDIUM',
                `condition` VARCHAR(256) DEFAULT NULL,
                `channels` VARCHAR(128) DEFAULT NULL,
                `enabled` TINYINT DEFAULT 1,
                `trigger_count` INT DEFAULT 0,
                `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
                `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                `deleted` TINYINT DEFAULT 0,
                PRIMARY KEY (`id`),
                KEY `idx_enabled` (`enabled`),
                KEY `idx_type` (`type`)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='告警规则表'
            """;
    }

    private String getCrawlerTaskDDL() {
        return """
            CREATE TABLE `crawler_task` (
                `id` BIGINT NOT NULL AUTO_INCREMENT,
                `spider_name` VARCHAR(64) NOT NULL,
                `source_type` VARCHAR(32) DEFAULT NULL,
                `status` VARCHAR(32) DEFAULT 'STOPPED',
                `instance_ip` VARCHAR(64) DEFAULT NULL,
                `last_heartbeat` DATETIME DEFAULT NULL,
                `today_count` BIGINT DEFAULT 0,
                `total_count` BIGINT DEFAULT 0,
                `today_success` BIGINT DEFAULT 0,
                `today_failed` BIGINT DEFAULT 0,
                `success_rate` DECIMAL(5,2) DEFAULT 0.00,
                `avg_speed` DECIMAL(5,2) DEFAULT 0.00,
                `queue_remaining` BIGINT DEFAULT 0,
                `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
                `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                `deleted` TINYINT DEFAULT 0,
                PRIMARY KEY (`id`),
                UNIQUE KEY `uk_spider_name` (`spider_name`),
                KEY `idx_status` (`status`),
                KEY `idx_last_heartbeat` (`last_heartbeat`)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='爬虫任务表'
            """;
    }

    private String getOperationLogDDL() {
        return """
            CREATE TABLE `sys_operation_log` (
                `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
                `user_id` BIGINT COMMENT '操作用户ID',
                `username` VARCHAR(50) COMMENT '用户名',
                `operation` VARCHAR(200) COMMENT '操作描述',
                `method` VARCHAR(200) COMMENT '请求方法',
                `request_url` VARCHAR(500) COMMENT '请求URL',
                `request_method` VARCHAR(10) COMMENT '请求方式',
                `request_params` TEXT COMMENT '请求参数',
                `request_body` TEXT COMMENT '请求体',
                `response_status` INT COMMENT '响应状态码',
                `response_result` TEXT COMMENT '响应结果',
                `ip` VARCHAR(50) COMMENT 'IP地址',
                `ip_location` VARCHAR(200) COMMENT 'IP地理位置',
                `user_agent` VARCHAR(500) COMMENT 'UserAgent',
                `cost_time` BIGINT COMMENT '耗时(ms)',
                `status` TINYINT DEFAULT 1 COMMENT '状态: 0=异常, 1=正常',
                `error_message` TEXT COMMENT '错误信息',
                `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                PRIMARY KEY (`id`),
                KEY `idx_user_id` (`user_id`),
                KEY `idx_create_time` (`create_time`),
                KEY `idx_username` (`username`)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表'
            """;
    }

    private String getAuditLogDDL() {
        return """
            CREATE TABLE `sys_audit_log` (
                `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
                `category` VARCHAR(50) NOT NULL COMMENT '日志类别',
                `level` VARCHAR(20) NOT NULL COMMENT '级别',
                `message` VARCHAR(500) NOT NULL COMMENT '日志消息',
                `username` VARCHAR(50) COMMENT '操作用户',
                `ip` VARCHAR(50) COMMENT 'IP地址',
                `details` TEXT COMMENT '详细信息',
                `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                PRIMARY KEY (`id`),
                KEY `idx_category` (`category`),
                KEY `idx_username` (`username`),
                KEY `idx_create_time` (`create_time`)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='审计日志表'
            """;
    }
}
