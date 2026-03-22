-- 智舆云 系统管理建表语句
-- 数据库: zhiyu_cloud

-- ==================== 用户表 ====================
CREATE TABLE `sys_user` (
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
CREATE TABLE `sys_role` (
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
CREATE TABLE `sys_permission` (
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
CREATE TABLE `sys_user_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- ==================== 角色权限关联表 ====================
CREATE TABLE `sys_role_permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT NOT NULL COMMENT '权限ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
    KEY `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';

-- ==================== 系统配置表 ====================
CREATE TABLE `sys_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '配置ID',
    `config_key` VARCHAR(100) NOT NULL COMMENT '配置键',
    `config_value` TEXT COMMENT '配置值',
    `config_type` VARCHAR(50) NOT NULL COMMENT '配置类型: llm/crawler/alert/system',
    `category_id` BIGINT DEFAULT NULL COMMENT '分类ID',
    `data_type` VARCHAR(20) DEFAULT 'string' COMMENT '值类型: string/number/boolean/json',
    `description` VARCHAR(255) COMMENT '配置描述',
    `valid_values` VARCHAR(500) DEFAULT NULL COMMENT '有效值范围 (逗号分隔)',
    `is_encrypted` TINYINT DEFAULT 0 COMMENT '是否加密: 0=否, 1=是',
    `is_dynamic` TINYINT DEFAULT 1 COMMENT '是否动态生效: 0=否, 1=是',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0禁用 1启用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`),
    KEY `idx_config_type` (`config_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- ==================== 操作日志表 ====================
CREATE TABLE `sys_operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `user_id` BIGINT COMMENT '操作用户ID',
    `username` VARCHAR(50) COMMENT '用户名',
    `operation` VARCHAR(100) COMMENT '操作描述',
    `method` VARCHAR(200) COMMENT '请求方法',
    `request_url` VARCHAR(500) COMMENT '请求URL',
    `request_method` VARCHAR(10) COMMENT '请求方式',
    `request_params` TEXT COMMENT '请求参数',
    `response_result` TEXT COMMENT '响应结果',
    `ip` VARCHAR(50) COMMENT 'IP地址',
    `user_agent` VARCHAR(500) COMMENT 'UserAgent',
    `cost_time` BIGINT COMMENT '耗时(ms)',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0异常 1正常',
    `error_message` TEXT COMMENT '错误信息',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- ==================== 初始管理员账号 ====================
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `email`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', 'admin@example.com', 1);

-- ==================== 初始角色 ====================
INSERT INTO `sys_role` (`role_code`, `role_name`, `description`, `status`) VALUES
('SUPER_ADMIN', '超级管理员', '系统超级管理员，拥有所有权限', 1),
('ADMIN', '管理员', '系统管理员，拥有大部分权限', 1),
('USER', '普通用户', '普通用户，仅有查看权限', 1);

-- ==================== 初始权限 ====================
INSERT INTO `sys_permission` (`permission_code`, `permission_name`, `parent_id`, `permission_type`, `path`, `component`, `icon`, `sort_order`) VALUES
('dashboard', '监控大屏', 0, 'menu', '/dashboard', 'dashboard/index', 'Monitor', 1),
('sentiment', '舆情管理', 0, 'menu', '/sentiment', 'sentiment/index', 'Document', 2),
('sentiment:list', '舆情列表', 2, 'menu', '/sentiment/list', 'sentiment/list', '', 1),
('sentiment:detail', '舆情详情', 2, 'menu', '/sentiment/detail', 'sentiment/detail', '', 2),
('report', '报告管理', 0, 'menu', '/report', 'report/index', 'DocumentCopy', 3),
('report:generate', '生成报告', 5, 'button', '', '', '', 1),
('report:download', '下载报告', 5, 'button', '', '', '', 2),
('crawler', '爬虫管理', 0, 'menu', '/crawler', 'crawler/index', 'Connection', 4),
('crawler:start', '启动爬虫', 7, 'button', '', '', '', 1),
('crawler:stop', '停止爬虫', 7, 'button', '', '', '', 2),
('crawler:config', '爬虫配置', 7, 'menu', '/crawler/config', 'crawler/config', '', 3),
('system', '系统管理', 0, 'menu', '/system', 'system/index', 'Setting', 5),
('system:user', '用户管理', 12, 'menu', '/system/user', 'system/user', '', 1),
('system:role', '角色管理', 12, 'menu', '/system/role', 'system/role', '', 2),
('system:config', '系统配置', 12, 'menu', '/system/config', 'system/config', '', 3),
('system:log', '操作日志', 12, 'menu', '/system/log', 'system/log', '', 4);

-- ==================== 用户角色关联 ====================
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (1, 1);

-- ==================== 角色权限关联 ====================
-- 超级管理员拥有所有权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, `id` FROM `sys_permission` WHERE `status` = 1 AND `deleted` = 0;

-- 管理员拥有除系统管理外的所有权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 2, `id` FROM `sys_permission` WHERE `permission_code` NOT LIKE 'system:%' AND `status` = 1 AND `deleted` = 0;

-- 普通用户仅有查看权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 3, `id` FROM `sys_permission` WHERE `permission_code` IN ('dashboard', 'sentiment', 'sentiment:list', 'sentiment:detail', 'report', 'report:download');

-- ==================== 初始系统配置 ====================
INSERT INTO `sys_config` (`config_key`, `config_value`, `config_type`, `data_type`, `description`, `is_dynamic`, `sort_order`) VALUES
-- LLM配置
('llm.default_provider', 'wenxin', 'llm', 'string', '默认LLM提供商', 1, 1),
('llm.enabled', 'true', 'llm', 'boolean', '是否启用LLM分析', 1, 2),
('llm.max_input_length', '4000', 'llm', 'number', '最大输入长度', 1, 3),
('llm.providers.wenxin.api_key', '', 'llm', 'string', '文心一言API Key', 1, 10),
('llm.providers.wenxin.secret_key', '', 'llm', 'string', '文心一言Secret Key', 1, 11),
('llm.providers.wenxin.model', 'ernie-4.0-8k', 'llm', 'string', '文心一言模型', 1, 12),
('llm.providers.wenxin.temperature', '0.3', 'llm', 'number', '温度参数', 1, 13),
('llm.providers.qwen.api_key', '', 'llm', 'string', '通义千问API Key', 1, 20),
('llm.providers.qwen.model', 'qwen-turbo', 'llm', 'string', '通义千问模型', 1, 21),
('llm.providers.gpt.api_key', '', 'llm', 'string', 'GPT API Key', 1, 30),
('llm.providers.gpt.model', 'gpt-4o', 'llm', 'string', 'GPT模型', 1, 31),

-- 爬虫配置
('crawler.api.base_url', 'http://localhost:8081', 'crawler', 'string', '爬虫API地址', 1, 1),
('crawler.heartbeat.interval', '30000', 'crawler', 'number', '心跳间隔(毫秒)', 1, 2),
('crawler.heartbeat.timeout', '120000', 'crawler', 'number', '心跳超时(毫秒)', 1, 3),
('crawler.retry.max_attempts', '3', 'crawler', 'number', '最大重试次数', 1, 4),

-- 告警配置
('alert.enabled', 'true', 'alert', 'boolean', '启用告警', 1, 1),
('alert.risk_threshold', 'HIGH', 'alert', 'string', '触发告警的风险等级', 1, 2),
('alert.channels.dingtalk.enabled', 'false', 'alert', 'boolean', '启用钉钉通知', 1, 10),
('alert.channels.dingtalk.webhook_url', '', 'alert', 'string', '钉钉Webhook地址', 1, 11),
('alert.channels.dingtalk.secret', '', 'alert', 'string', '钉钉加签密钥', 1, 12),
('alert.channels.email.enabled', 'false', 'alert', 'boolean', '启用邮件通知', 1, 20),
('alert.channels.email.recipients', 'admin@example.com', 'alert', 'string', '邮件收件人', 1, 21);
