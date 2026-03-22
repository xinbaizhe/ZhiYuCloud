# 更新日志

所有重要的项目变更都将记录在此文件中。格式基于 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.0.0/)。

## [1.0.0] - 2024-01-01

### 新增

#### 核心功能
- 多源数据采集支持 (新闻、微博、知乎、贴吧)
- 大模型情感分析 (文心一言、通义千问、GPT-4o)
- 主题提取与关键词提取
- 风险评估与告警
- 结构化报告生成
- 实时监控大屏

#### 后端模块
- `zhiyu-admin` - Spring Boot主应用
- `zhiyu-analysis` - LLM分析模块
- `zhiyu-common` - 公共工具模块
- `zhiyu-crawler-monitor` - 爬虫监控模块
- `zhiyu-report` - 报告生成模块

#### 前端功能
- 舆情监控大屏 (Dashboard)
- 舆情数据查询列表
- 报告管理
- 系统配置

#### 部署
- Docker Compose编排
- 一键部署脚本
- 健康检查脚本

### 技术特性
- Spring Boot 3.2 + Spring Cloud 2023
- Elasticsearch 8.11 全文检索
- XXL-Job 分布式任务调度
- Nacos 配置中心
- LangChain4j LLM框架
- Scrapy + Scrapy-Redis 分布式爬虫
- Vue 3 + Element-Plus + ECharts

### Bug修复
- 初始版本无历史Bug

### 文档
- 完整README文档
- 贡献指南
- 部署文档
