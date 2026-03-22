-- =============================================
-- 智舆云 - 数据库初始化脚本 (自动建表)
-- =============================================

-- ==================== 用户表 ====================
CREATE TABLE IF NOT EXISTS `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码(加密存储)',
    `nickname` VARCHAR(50) COMMENT '昵称',
    `email` VARCHAR(100) COMMENT '邮箱',
    `phone` VARCHAR(20) COMMENT '手机号',
    `avatar` VARCHAR(255) COMMENT '头像URL',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0禁用 1启用',
    `last_login_time` DATETIME COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(50) COMMENT '最后登录IP',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记: 0未删除 1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- ==================== 角色表 ====================
CREATE TABLE IF NOT EXISTS `sys_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `role_code` VARCHAR(50) NOT NULL COMMENT '角色代码',
    `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `description` VARCHAR(255) COMMENT '角色描述',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0禁用 1启用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统角色表';

-- ==================== 权限表 ====================
CREATE TABLE IF NOT EXISTS `sys_permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '权限ID',
    `permission_code` VARCHAR(100) NOT NULL COMMENT '权限代码',
    `permission_name` VARCHAR(50) NOT NULL COMMENT '权限名称',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父权限ID',
    `permission_type` VARCHAR(20) NOT NULL COMMENT '权限类型: menu/button/api',
    `path` VARCHAR(255) COMMENT '路由路径',
    `component` VARCHAR(255) COMMENT '组件路径',
    `icon` VARCHAR(50) COMMENT '图标',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0禁用 1启用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_permission_code` (`permission_code`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统权限表';

-- ==================== 用户角色关联表 ====================
CREATE TABLE IF NOT EXISTS `sys_user_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- ==================== 角色权限关联表 ====================
CREATE TABLE IF NOT EXISTS `sys_role_permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT NOT NULL COMMENT '权限ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
    KEY `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';

-- ==================== 配置分类表 ====================
CREATE TABLE IF NOT EXISTS `config_category` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `category_key` VARCHAR(50) NOT NULL UNIQUE COMMENT '分类键',
    `category_name` VARCHAR(100) NOT NULL COMMENT '分类名称',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '描述',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0=禁用, 1=启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0=未删除, 1=已删除',
    INDEX `idx_category_key` (`category_key`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='配置分类表';

-- ==================== 系统配置表 ====================
CREATE TABLE IF NOT EXISTS `sys_config` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `config_key` VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    `config_value` TEXT COMMENT '配置值',
    `config_type` VARCHAR(50) NOT NULL COMMENT '配置类型: llm/crawler/alert/system',
    `category_id` BIGINT DEFAULT NULL COMMENT '分类ID',
    `data_type` VARCHAR(20) DEFAULT 'string' COMMENT '数据类型: string/number/boolean/json',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '描述',
    `valid_values` VARCHAR(500) DEFAULT NULL COMMENT '有效值范围 (逗号分隔)',
    `is_encrypted` TINYINT DEFAULT 0 COMMENT '是否加密: 0=否, 1=是',
    `is_dynamic` TINYINT DEFAULT 1 COMMENT '是否动态生效: 0=否, 1=是',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0=禁用, 1=启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0=未删除, 1=已删除',
    INDEX `idx_config_key` (`config_key`),
    INDEX `idx_config_type` (`config_type`),
    INDEX `idx_category_id` (`category_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- ==================== 操作日志表 ====================
CREATE TABLE IF NOT EXISTS `sys_operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `user_id` BIGINT COMMENT '操作用户ID',
    `username` VARCHAR(50) COMMENT '用户名',
    `operation` VARCHAR(200) COMMENT '操作描述',
    `method` VARCHAR(200) COMMENT '请求方法',
    `request_url` VARCHAR(500) COMMENT '请求URL',
    `request_method` VARCHAR(10) COMMENT '请求方式(GET/POST等)',
    `request_params` TEXT COMMENT '请求参数(脱敏后)',
    `request_body` TEXT COMMENT '请求体(脱敏后)',
    `response_status` INT COMMENT '响应状态码',
    `response_result` TEXT COMMENT '响应结果(脱敏后)',
    `ip` VARCHAR(50) COMMENT 'IP地址',
    `ip_location` VARCHAR(200) COMMENT 'IP地理位置',
    `user_agent` VARCHAR(500) COMMENT 'UserAgent',
    `cost_time` BIGINT COMMENT '耗时(ms)',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0=异常, 1=正常',
    `error_message` TEXT COMMENT '错误信息',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_create_time` (`create_time`),
    INDEX `idx_ip` (`ip`),
    INDEX `idx_operation` (`operation`(100))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- ==================== 审计日志表 ====================
CREATE TABLE IF NOT EXISTS `sys_audit_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `category` VARCHAR(50) NOT NULL COMMENT '日志类别: LOGIN/LOGOUT/CONFIG/SECURITY',
    `level` VARCHAR(20) NOT NULL COMMENT '级别: INFO/WARN/ERROR',
    `message` VARCHAR(500) NOT NULL COMMENT '日志消息',
    `username` VARCHAR(50) COMMENT '操作用户',
    `ip` VARCHAR(50) COMMENT 'IP地址',
    `details` TEXT COMMENT '详细信息(JSON)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_category` (`category`),
    INDEX `idx_level` (`level`),
    INDEX `idx_username` (`username`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='审计日志表';

-- ==================== 登录日志表 ====================
CREATE TABLE IF NOT EXISTS `sys_login_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `login_status` TINYINT NOT NULL COMMENT '登录状态: 0=失败, 1=成功',
    `login_type` VARCHAR(20) DEFAULT 'NORMAL' COMMENT '登录类型: NORMAL/PASSWORD_RESET/TOKEN_REFRESH',
    `ip` VARCHAR(50) COMMENT 'IP地址',
    `ip_location` VARCHAR(200) COMMENT 'IP地理位置',
    `user_agent` VARCHAR(500) COMMENT 'UserAgent',
    `fail_reason` VARCHAR(200) COMMENT '失败原因',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_username` (`username`),
    INDEX `idx_create_time` (`create_time`),
    INDEX `idx_ip` (`ip`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='登录日志表';

-- ==================== 账户锁定记录表 ====================
CREATE TABLE IF NOT EXISTS `sys_account_lock` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `lock_type` VARCHAR(20) NOT NULL COMMENT '锁定类型: MANUAL/AUTO',
    `lock_reason` VARCHAR(200) COMMENT '锁定原因',
    `locked_by` VARCHAR(50) COMMENT '锁定人(MANUAL时)',
    `locked_at` DATETIME NOT NULL COMMENT '锁定时间',
    `unlocked_at` DATETIME COMMENT '解锁时间',
    `expire_at` DATETIME COMMENT '自动解锁时间',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0=已解锁, 1=锁定中',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username_active` (`username`, `status`),
    INDEX `idx_expire_at` (`expire_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='账户锁定记录表';

-- ==================== 密码修改历史表 ====================
CREATE TABLE IF NOT EXISTS `sys_password_history` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `password` VARCHAR(255) NOT NULL COMMENT '加密后的密码',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='密码修改历史表';

-- ==================== 告警记录表 ====================
CREATE TABLE IF NOT EXISTS `alert_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `alert_type` VARCHAR(20) NOT NULL COMMENT '告警类型: SENTIMENT/CRAWLER/SYSTEM',
    `alert_level` VARCHAR(20) NOT NULL COMMENT '告警级别: LOW/MEDIUM/HIGH/CRITICAL',
    `sentiment_data_id` VARCHAR(64) DEFAULT NULL COMMENT '关联的舆情数据ID',
    `title` VARCHAR(255) DEFAULT NULL COMMENT '舆情标题/告警标题',
    `source` VARCHAR(100) DEFAULT NULL COMMENT '舆情来源',
    `url` VARCHAR(500) DEFAULT NULL COMMENT '舆情链接',
    `risk_level` VARCHAR(20) DEFAULT NULL COMMENT '风险等级',
    `risk_points` TEXT DEFAULT NULL COMMENT '风险点描述',
    `sentiment` VARCHAR(20) DEFAULT NULL COMMENT '情感分析结果',
    `content` TEXT DEFAULT NULL COMMENT '告警内容',
    `notify_channel` VARCHAR(50) DEFAULT 'NONE' COMMENT '通知渠道: DINGTALK/EMAIL/WECHAT/NONE',
    `notify_status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '通知状态: PENDING/SENT/FAILED',
    `notify_error` TEXT DEFAULT NULL COMMENT '通知失败原因',
    `alert_time` DATETIME DEFAULT NULL COMMENT '告警时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0=未删除, 1=已删除',
    PRIMARY KEY (`id`),
    INDEX `idx_alert_type` (`alert_type`),
    INDEX `idx_alert_level` (`alert_level`),
    INDEX `idx_sentiment_data_id` (`sentiment_data_id`),
    INDEX `idx_alert_time` (`alert_time`),
    INDEX `idx_notify_status` (`notify_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='告警记录表';
