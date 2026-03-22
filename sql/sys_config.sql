-- =============================================
-- 智舆云 - 系统配置表
-- =============================================

-- 配置分类表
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

-- 系统配置表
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

-- 配置历史记录表
CREATE TABLE IF NOT EXISTS `sys_config_history` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `config_id` BIGINT NOT NULL COMMENT '配置ID',
    `config_key` VARCHAR(100) NOT NULL COMMENT '配置键',
    `old_value` TEXT COMMENT '旧值',
    `new_value` TEXT COMMENT '新值',
    `change_type` VARCHAR(20) DEFAULT 'update' COMMENT '变更类型: create/update/delete',
    `operator` VARCHAR(64) DEFAULT NULL COMMENT '操作人',
    `operator_ip` VARCHAR(50) DEFAULT NULL COMMENT '操作IP',
    `change_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '变更时间',
    INDEX `idx_config_id` (`config_id`),
    INDEX `idx_change_time` (`change_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='配置历史记录表';

-- =============================================
-- 初始数据
-- =============================================

-- 配置分类
INSERT INTO `config_category` (`category_key`, `category_name`, `description`, `sort_order`) VALUES
('llm', '大模型配置', 'LLM模型相关配置', 1),
('crawler', '爬虫配置', '爬虫调度相关配置', 2),
('alert', '告警配置', '告警通知相关配置', 3),
('system', '系统配置', '系统基础配置', 4);

-- LLM配置
INSERT INTO `sys_config` (`config_key`, `config_value`, `config_type`, `category_id`, `data_type`, `description`, `valid_values`, `is_dynamic`, `sort_order`) VALUES
-- LLM通用配置
('llm.default_provider', 'wenxin', 'llm', 1, 'string', '默认LLM提供商', 'wenxin,qwen,gpt', 1, 1),
('llm.enabled', 'true', 'llm', 1, 'boolean', '是否启用LLM分析', NULL, 1, 2),

-- 文心一言配置
('llm.providers.wenxin.enabled', 'false', 'llm', 1, 'boolean', '启用文心一言', NULL, 1, 10),
('llm.providers.wenxin.api_key', '', 'llm', 1, 'string', '文心一言API Key', NULL, 1, 11),
('llm.providers.wenxin.secret_key', '', 'llm', 1, 'string', '文心一言Secret Key', NULL, 1, 12),
('llm.providers.wenxin.model', 'ernie-4.0-8k', 'llm', 1, 'string', '文心一言模型', 'ernie-4.0-8k,ernie-3.5-8k', 1, 13),
('llm.providers.wenxin.temperature', '0.3', 'llm', 1, 'number', '温度参数', '0,1', 1, 14),
('llm.providers.wenxin.top_p', '0.8', 'llm', 1, 'number', 'top_p参数', '0,1', 1, 15),
('llm.providers.wenxin.max_tokens', '2048', 'llm', 1, 'number', '最大Token数', NULL, 1, 16),

-- 通义千问配置
('llm.providers.qwen.enabled', 'false', 'llm', 1, 'boolean', '启用通义千问', NULL, 1, 20),
('llm.providers.qwen.api_key', '', 'llm', 1, 'string', '通义千问API Key', NULL, 1, 21),
('llm.providers.qwen.model', 'qwen-turbo', 'llm', 1, 'string', '通义千问模型', 'qwen-turbo,qwen-plus', 1, 22),
('llm.providers.qwen.temperature', '0.3', 'llm', 1, 'number', '温度参数', '0,1', 1, 23),
('llm.providers.qwen.max_tokens', '2048', 'llm', 1, 'number', '最大Token数', NULL, 1, 24),

-- GPT配置
('llm.providers.gpt.enabled', 'false', 'llm', 1, 'boolean', '启用GPT', NULL, 1, 30),
('llm.providers.gpt.api_key', '', 'llm', 1, 'string', 'OpenAI API Key', NULL, 1, 31),
('llm.providers.gpt.model', 'gpt-4o', 'llm', 1, 'string', 'GPT模型', 'gpt-4o,gpt-4-turbo,gpt-3.5-turbo', 1, 32),
('llm.providers.gpt.base_url', 'https://api.openai.com/v1', 'llm', 1, 'string', 'API地址', NULL, 1, 33),
('llm.providers.gpt.temperature', '0.3', 'llm', 1, 'number', '温度参数', '0,1', 1, 34),
('llm.providers.gpt.max_tokens', '2048', 'llm', 1, 'number', '最大Token数', NULL, 1, 35);

-- 爬虫配置
INSERT INTO `sys_config` (`config_key`, `config_value`, `config_type`, `category_id`, `data_type`, `description`, `is_dynamic`, `sort_order`) VALUES
('crawler.api.base_url', 'http://localhost:8081', 'crawler', 2, 'string', '爬虫API地址', 1, 1),
('crawler.heartbeat.interval', '30000', 'crawler', 2, 'number', '心跳间隔(毫秒)', 1, 2),
('crawler.heartbeat.timeout', '120000', 'crawler', 2, 'number', '心跳超时(毫秒)', 1, 3),
('crawler.retry.max_attempts', '3', 'crawler', 2, 'number', '最大重试次数', 1, 4),
('crawler.concurrent_requests', '16', 'crawler', 2, 'number', '并发请求数', 1, 5),
('crawler.download_delay', '0.5', 'crawler', 2, 'number', '下载延迟(秒)', 1, 6);

-- 告警配置
INSERT INTO `sys_config` (`config_key`, `config_value`, `config_type`, `category_id`, `data_type`, `description`, `is_dynamic`, `sort_order`) VALUES
('alert.enabled', 'true', 'alert', 3, 'boolean', '启用告警', 1, 1),
('alert.risk_threshold', 'HIGH', 'alert', 3, 'string', '触发告警的风险等级', 'LOW,MEDIUM,HIGH', 1, 2),

-- 钉钉配置
('alert.channels.dingtalk.enabled', 'false', 'alert', 3, 'boolean', '启用钉钉通知', 1, 10),
('alert.channels.dingtalk.webhook_url', '', 'alert', 3, 'string', '钉钉Webhook地址', NULL, 1, 11),
('alert.channels.dingtalk.secret', '', 'alert', 3, 'string', '钉钉加签密钥', NULL, 1, 12),

-- 邮件配置
('alert.channels.email.enabled', 'false', 'alert', 3, 'boolean', '启用邮件通知', 1, 20),
('alert.channels.email.host', 'smtp.example.com', 'alert', 3, 'string', 'SMTP服务器', NULL, 1, 21),
('alert.channels.email.port', '587', 'alert', 3, 'number', 'SMTP端口', NULL, 1, 22),
('alert.channels.email.username', '', 'alert', 3, 'string', '用户名', NULL, 1, 23),
('alert.channels.email.password', '', 'alert', 3, 'string', '密码', NULL, 1, 24),
('alert.channels.email.from', '', 'alert', 3, 'string', '发件人', NULL, 1, 25),
('alert.channels.email.to', '', 'alert', 3, 'string', '收件人(逗号分隔)', NULL, 1, 26),

-- 企业微信配置
('alert.channels.wechat.enabled', 'false', 'alert', 3, 'boolean', '启用企业微信通知', 1, 30),
('alert.channels.wechat.webhook_url', '', 'alert', 3, 'string', '企业微信Webhook地址', NULL, 1, 31);

-- =============================================
-- 视图：配置列表(带分类信息)
-- =============================================
CREATE OR REPLACE VIEW `v_sys_config_with_category` AS
SELECT
    c.id,
    c.config_key,
    c.config_value,
    c.config_type,
    c.category_id,
    cat.category_name,
    c.data_type,
    c.description,
    c.valid_values,
    c.is_encrypted,
    c.is_dynamic,
    c.status,
    c.create_time,
    c.update_time
FROM sys_config c
LEFT JOIN config_category cat ON c.category_id = cat.id
WHERE c.deleted = 0;
