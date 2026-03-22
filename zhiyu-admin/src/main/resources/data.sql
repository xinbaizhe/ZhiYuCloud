-- =============================================
-- 智舆云 - 初始数据 (自动初始化)
-- 密码: admin123 (BCrypt加密)
-- =============================================

-- ==================== 初始管理员账号 ====================
-- 密码: Admin@123 (需首次登录后修改)
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `email`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', 'admin@zhiyucloud.com', 1);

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

-- ==================== 配置分类 ====================
INSERT INTO `config_category` (`category_key`, `category_name`, `description`, `sort_order`) VALUES
('llm', '大模型配置', 'LLM模型相关配置', 1),
('crawler', '爬虫配置', '爬虫调度相关配置', 2),
('alert', '告警配置', '告警通知相关配置', 3),
('system', '系统配置', '系统基础配置', 4);

-- ==================== LLM配置 ====================
INSERT INTO `sys_config` (`config_key`, `config_value`, `config_type`, `category_id`, `data_type`, `description`, `valid_values`, `is_dynamic`, `sort_order`) VALUES
-- LLM通用配置
('llm.default_provider', 'wenxin', 'llm', 1, 'string', '默认LLM提供商', 'wenxin,qwen,gpt', 1, 1),
('llm.enabled', 'true', 'llm', 1, 'boolean', '是否启用LLM分析', NULL, 1, 2),
('llm.max_input_length', '4000', 'llm', 1, 'number', '最大输入长度', NULL, 1, 3),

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

-- ==================== 爬虫配置 ====================
INSERT INTO `sys_config` (`config_key`, `config_value`, `config_type`, `category_id`, `data_type`, `description`, `is_dynamic`, `sort_order`) VALUES
('crawler.api.base_url', 'http://localhost:8081', 'crawler', 2, 'string', '爬虫API地址', 1, 1),
('crawler.heartbeat.interval', '30000', 'crawler', 2, 'number', '心跳间隔(毫秒)', 1, 2),
('crawler.heartbeat.timeout', '120000', 'crawler', 2, 'number', '心跳超时(毫秒)', 1, 3),
('crawler.retry.max_attempts', '3', 'crawler', 2, 'number', '最大重试次数', 1, 4),
('crawler.concurrent_requests', '16', 'crawler', 2, 'number', '并发请求数', 1, 5),
('crawler.download_delay', '0.5', 'crawler', 2, 'number', '下载延迟(秒)', 1, 6);

-- ==================== 告警配置 ====================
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

-- ==================== 系统配置 ====================
INSERT INTO `sys_config` (`config_key`, `config_value`, `config_type`, `category_id`, `data_type`, `description`, `is_dynamic`, `sort_order`) VALUES
('system.site_name', '智舆云', 'system', 4, 'string', '系统名称', 1, 1),
('system.site_description', '舆情监测分析系统', 'system', 4, 'string', '系统描述', 1, 2),
('system.maintenance_mode', 'false', 'system', 4, 'boolean', '维护模式', 1, 3);
