-- ============================================
-- 舆情数据表 - 存储爬虫采集的舆情数据
-- ============================================

CREATE TABLE IF NOT EXISTS `sentiment_data` (
    `id` VARCHAR(64) NOT NULL COMMENT '唯一标识ID',
    `unique_id` VARCHAR(64) DEFAULT NULL COMMENT '去重ID',
    `source` VARCHAR(32) DEFAULT 'WEB' COMMENT '数据来源: WEB/NEWS/WEIBO/ZHIHU/BILIBILI/DOUYIN',
    `spider_name` VARCHAR(64) DEFAULT NULL COMMENT '爬虫名称',
    `title` VARCHAR(512) DEFAULT NULL COMMENT '标题',
    `content` TEXT COMMENT '正文内容',
    `summary` VARCHAR(1024) DEFAULT NULL COMMENT '摘要',
    `url` VARCHAR(1024) DEFAULT NULL COMMENT '原文URL',
    `source_site` VARCHAR(128) DEFAULT NULL COMMENT '来源网站',
    `author` VARCHAR(128) DEFAULT NULL COMMENT '作者/发布者',
    `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
    `keywords` VARCHAR(512) DEFAULT NULL COMMENT '关键词(逗号分隔)',
    `sentiment` VARCHAR(32) DEFAULT NULL COMMENT '情感分析: POSITIVE/NEGATIVE/NEUTRAL',
    `sentiment_score` DECIMAL(5,4) DEFAULT NULL COMMENT '情感强度(0-1)',
    `risk_level` VARCHAR(16) DEFAULT NULL COMMENT '风险等级: LOW/MEDIUM/HIGH',
    `risk_points` TEXT COMMENT '风险点描述',
    `hot_value` BIGINT DEFAULT 0 COMMENT '热度值',
    `status` VARCHAR(32) DEFAULT 'PENDING' COMMENT '状态: PENDING/ANALYZING/COMPLETED/FAILED',
    `raw_data` TEXT COMMENT '原始JSON数据',
    `crawl_time` DATETIME DEFAULT NULL COMMENT '爬取时间',
    `analyze_time` DATETIME DEFAULT NULL COMMENT '分析时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0=未删除, 1=已删除',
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='舆情数据表';

-- ============================================
-- 告警规则表
-- ============================================

CREATE TABLE IF NOT EXISTS `alert_rule` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '规则ID',
    `name` VARCHAR(128) NOT NULL COMMENT '规则名称',
    `type` VARCHAR(64) DEFAULT NULL COMMENT '规则类型: negative_threshold/keyword/data_anomaly/crawl_error',
    `level` VARCHAR(16) DEFAULT 'MEDIUM' COMMENT '告警级别: LOW/MEDIUM/HIGH',
    `condition` VARCHAR(256) DEFAULT NULL COMMENT '规则条件描述',
    `channels` VARCHAR(128) DEFAULT NULL COMMENT '通知渠道: email,dingtalk,wecom',
    `enabled` TINYINT DEFAULT 1 COMMENT '是否启用: 0=禁用, 1=启用',
    `trigger_count` INT DEFAULT 0 COMMENT '触发次数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_enabled` (`enabled`),
    KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='告警规则表';

-- ============================================
-- 爬虫任务表
-- ============================================

CREATE TABLE IF NOT EXISTS `crawler_task` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '任务ID',
    `spider_name` VARCHAR(64) NOT NULL COMMENT '爬虫名称',
    `source_type` VARCHAR(32) DEFAULT NULL COMMENT '数据源类型',
    `status` VARCHAR(32) DEFAULT 'STOPPED' COMMENT '状态: RUNNING/STOPPED/ERROR/OFFLINE',
    `instance_ip` VARCHAR(64) DEFAULT NULL COMMENT '实例IP',
    `last_heartbeat` DATETIME DEFAULT NULL COMMENT '最后心跳时间',
    `today_count` BIGINT DEFAULT 0 COMMENT '今日采集数量',
    `total_count` BIGINT DEFAULT 0 COMMENT '总采集数量',
    `today_success` BIGINT DEFAULT 0 COMMENT '今日成功数',
    `today_failed` BIGINT DEFAULT 0 COMMENT '今日失败数',
    `success_rate` DECIMAL(5,2) DEFAULT 0.00 COMMENT '成功率',
    `avg_speed` DECIMAL(5,2) DEFAULT 0.00 COMMENT '平均速度(条/分钟)',
    `queue_remaining` BIGINT DEFAULT 0 COMMENT '队列剩余',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_spider_name` (`spider_name`),
    KEY `idx_status` (`status`),
    KEY `idx_last_heartbeat` (`last_heartbeat`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='爬虫任务表';

-- ============================================
-- 告警记录表
-- ============================================

CREATE TABLE IF NOT EXISTS `alert_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `alert_type` VARCHAR(64) DEFAULT NULL COMMENT '告警类型: SENTIMENT/CRAWLER/SYSTEM',
    `alert_level` VARCHAR(16) DEFAULT NULL COMMENT '告警级别: LOW/MEDIUM/HIGH',
    `sentiment_data_id` VARCHAR(64) DEFAULT NULL COMMENT '关联舆情ID',
    `title` VARCHAR(256) DEFAULT NULL COMMENT '舆情标题',
    `source` VARCHAR(128) DEFAULT NULL COMMENT '舆情来源',
    `url` VARCHAR(1024) DEFAULT NULL COMMENT '舆情链接',
    `risk_level` VARCHAR(16) DEFAULT NULL COMMENT '风险等级',
    `risk_points` TEXT COMMENT '风险点描述',
    `sentiment` VARCHAR(32) DEFAULT NULL COMMENT '情感分析结果',
    `content` TEXT COMMENT '告警内容',
    `notify_channel` VARCHAR(32) DEFAULT NULL COMMENT '通知渠道: DINGTALK/EMAIL/WECHAT',
    `notify_status` VARCHAR(32) DEFAULT 'PENDING' COMMENT '通知状态: PENDING/SENT/FAILED',
    `notify_error` TEXT COMMENT '通知失败原因',
    `alert_time` DATETIME DEFAULT NULL COMMENT '告警时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_alert_type` (`alert_type`),
    KEY `idx_alert_level` (`alert_level`),
    KEY `idx_alert_time` (`alert_time`),
    KEY `idx_notify_status` (`notify_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='告警记录表';

-- ============================================
-- 报告表
-- ============================================

CREATE TABLE IF NOT EXISTS `report` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '报告ID',
    `title` VARCHAR(256) NOT NULL COMMENT '报告标题',
    `type` VARCHAR(32) DEFAULT NULL COMMENT '报告类型: DAILY/WEEKLY/MONTHLY/TOPIC',
    `format` VARCHAR(16) DEFAULT 'EXCEL' COMMENT '格式: PDF/EXCEL/WORD',
    `file_path` VARCHAR(512) DEFAULT NULL COMMENT '文件路径',
    `file_size` BIGINT DEFAULT 0 COMMENT '文件大小(字节)',
    `status` VARCHAR(32) DEFAULT 'GENERATING' COMMENT '状态: GENERATING/COMPLETED/FAILED',
    `keywords` VARCHAR(512) DEFAULT NULL COMMENT '关键词',
    `sources` VARCHAR(256) DEFAULT NULL COMMENT '数据源',
    `start_date` DATETIME DEFAULT NULL COMMENT '开始日期',
    `end_date` DATETIME DEFAULT NULL COMMENT '结束日期',
    `error_message` TEXT COMMENT '错误信息',
    `creator` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_type` (`type`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='报告表';
