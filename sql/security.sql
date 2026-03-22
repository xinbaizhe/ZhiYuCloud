-- =============================================
-- 智舆云 - 安全增强建表语句
-- =============================================

-- 操作日志表（增强版）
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

-- 审计日志表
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

-- 登录日志表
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

-- 用户账户锁定记录表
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

-- 敏感操作记录表
CREATE TABLE IF NOT EXISTS `sys_sensitive_operation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `operation_type` VARCHAR(50) NOT NULL COMMENT '操作类型',
    `operation_desc` VARCHAR(200) COMMENT '操作描述',
    `user_id` BIGINT COMMENT '操作用户ID',
    `username` VARCHAR(50) COMMENT '用户名',
    `ip` VARCHAR(50) COMMENT 'IP地址',
    `request_params` TEXT COMMENT '请求参数',
    `result` TEXT COMMENT '操作结果',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0=失败, 1=成功',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_operation_type` (`operation_type`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='敏感操作记录表';

-- 初始管理员密码强度说明:
-- 默认密码: admin123 (应首次登录后强制修改)
-- 密码策略: 最少8位, 包含大小写字母、数字、特殊字符中的至少3种

-- 密码修改历史表(用于防止密码重用)
CREATE TABLE IF NOT EXISTS `sys_password_history` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `password` VARCHAR(255) NOT NULL COMMENT '加密后的密码',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='密码修改历史表';
