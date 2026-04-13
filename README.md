# 智舆云 (ZhiYu Cloud)

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-17-green.svg)](https://adoptium.com)
[![Python](https://img.shields.io/badge/Python-3.10%2B-green.svg)](https://www.python.org)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Vue](https://img.shields.io/badge/Vue-3.x-green.svg)](https://vuejs.org)

> 基于 Java + Vue 3 + Python 爬虫的舆情监测分析系统
>
> 完整实现「数据采集 → 数据清洗 → 舆情分析 → 告警推送 → 可视化」全流程

---

## 核心特性

| 特性 | 说明 |
|------|------|
| **多源采集** | Scrapy 分布式爬虫，支持新闻、微博、知乎、贴吧等平台 |
| **LLM 智能分析** | 基于 LangChain4j，支持文心一言、通义千问 |
| **实时告警** | 邮件、钉钉、企业微信多渠道推送 |
| **RBAC 权限管理** | 用户、角色、菜单精细化权限控制 |
| **动态配置** | 配置中心热更新，无需重启服务 |
| **安全加固** | JWT 认证、登录限流、账户锁定、Prompt 注入防护 |

---

## 系统架构

```
┌─────────────────────────────────────────────────────────────┐
│                      前端展示层                              │
│               Vue 3 + Element Plus + ECharts                │
└─────────────────────────────────────────────────────────────┘
                            │ HTTP/API
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                      应用服务层                              │
│          Spring Boot 3.2 + Spring Security 6               │
│                                                             │
│   认证服务  │  爬虫调度  │  舆情分析  │  报告生成            │
└─────────────────────────────────────────────────────────────┘
                            │
        ┌───────────────────┼───────────────────┐
        ▼                   ▼                   ▼
┌───────────────┐   ┌───────────────┐   ┌───────────────┐
│   数据存储层   │   │   消息队列    │   │   LLM 服务     │
│  MySQL        │   │   Redis      │   │  文心/通义     │
│  Elasticsearch│   │              │   │               │
│  Redis        │   │              │   │               │
└───────────────┘   └───────────────┘   └───────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                      爬虫节点层                              │
│              Scrapy + Scrapy-Redis                          │
│    news_spider │ weibo_spider │ zhihu_spider │ tieba_spider │
└─────────────────────────────────────────────────────────────┘
```

---

## 技术栈

| 分类 | 技术 | 版本 |
|------|------|------|
| **后端框架** | Spring Boot + Spring Security | 3.2 / 6.x |
| **持久化** | MyBatis-Plus + MySQL | 3.8.x / 8.0 |
| **缓存** | Redis (Spring Data Redis) | 7.x |
| **搜索引擎** | Elasticsearch | 7.17 |
| **LLM 框架** | LangChain4j | 1.x |
| **爬虫框架** | Scrapy + Scrapy-Redis | 2.11 / 0.7.3 |
| **前端框架** | Vue 3 + Element Plus + ECharts | 3.x / 2.x / 5.x |
| **构建工具** | Maven + npm | 3.9+ / 9.x |

---

## 项目结构

```
ZhiyuCloud/
├── zhiyu-admin/                 # Spring Boot 主应用
│   └── src/main/java/com/zhiyu/
│       ├── controller/           # REST API 控制器
│       ├── service/              # 业务服务层
│       │   └── impl/             # 服务实现
│       ├── mapper/               # MyBatis Mapper
│       ├── entity/               # 实体类
│       ├── config/               # 配置类 (Security/Redis/ES)
│       ├── filter/               # 过滤器 (JWT/RateLimit)
│       ├── exception/            # 全局异常处理
│       └── aspect/               # AOP 切面
│
├── zhiyu-common/                 # 公共模块
│   └── src/main/java/com/zhiyu/common/
│       ├── dto/                  # 数据传输对象
│       ├── result/               # 统一响应封装
│       └── exception/            # 业务异常
│
├── zhiyu-analysis/               # 分析模块（待开发）
│
├── frontend/                     # Vue 3 前端
│   ├── src/
│   │   ├── api/                 # API 接口封装
│   │   ├── router/              # 路由配置
│   │   ├── stores/              # Pinia 状态管理
│   │   ├── views/               # 页面组件
│   │   ├── components/          # 公共组件
│   │   └── styles/              # 全局样式
│   └── package.json
│
├── scrapers/                     # Python 爬虫
│   ├── zhiyu_scrapers/
│   │   ├── spiders/             # 爬虫实现
│   │   ├── pipelines/           # 数据处理管道
│   │   └── middlewares/         # 中间件
│   └── requirements.txt
│
├── docs/                         # 文档
│   └── architecture.md           # 架构设计文档
│
├── sql/                          # 数据库脚本
│   ├── sys_user.sql             # 用户权限表
│   ├── sys_config.sql           # 系统配置表
│   ├── security.sql             # 安全审计表
│   └── sentiment_data.sql       # 舆情数据表
│
├── deploy/                       # 部署配置
│   ├── docker-compose/          # Docker 编排
│   └── scripts/                 # 部署脚本
│
└── README.md                     # 本文档
```

---

## 快速开始

### 环境要求

- JDK 17+ / Maven 3.8+
- Python 3.10+ / Node.js 18+
- Redis 6.0+ / MySQL 8.0+
- Elasticsearch 7.17
- 推荐配置: 4核CPU / 8GB内存 / 100GB磁盘

### 方式一：本地开发

```bash
# 1. 构建后端
cd zhiyu-admin
mvn clean install -pl ../zhiyu-common -DskipTests
mvn spring-boot:run

# 2. 启动前端（新窗口）
cd frontend
npm install
npm run dev
```

### 方式二：Docker 部署

```bash
cd deploy
docker-compose up -d
```

---

## 访问地址

| 服务 | 地址 | 默认账号 |
|------|------|----------|
| 前端界面 | http://localhost:5173 | admin / Admin@123 |
| API 文档 | http://localhost:8080/doc.html | - |

## API 概览

### 认证接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/auth/login` | 用户登录 |
| POST | `/api/auth/register` | 用户注册 |
| POST | `/api/auth/logout` | 登出 |
| GET | `/api/auth/userinfo` | 获取用户信息 |

### 爬虫管理

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/crawler/start/{spiderName}` | 启动爬虫 |
| POST | `/api/crawler/stop/{spiderName}` | 停止爬虫 |
| GET | `/api/crawler/status/{spiderName}` | 爬虫状态 |
| POST | `/api/crawler/push` | 接收爬虫数据 |

### 舆情分析

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/sentiment/search` | 搜索舆情数据 |
| GET | `/api/sentiment/stats` | 舆情统计 |
| POST | `/api/sentiment/analyze` | 手动触发分析 |

详细 API 文档请访问: http://localhost:8080/doc.html

---

## 安全特性

| 特性 | 说明 |
|------|------|
| **JWT 认证** | Token 版本控制、防篡改签名 |
| **登录保护** | 失败锁定 (5次/15分钟)、限流 (10次/分钟) |
| **API 限流** | 基于 IP 的分布式限流 |
| **敏感数据** | 邮箱/手机号脱敏、密码加密存储 |
| **Prompt 防护** | XML 转义、注入模式检测 |
| **审计日志** | 登录、操作、配置变更全记录 |

---

## 扩展开发

### 新增爬虫数据源

1. 在 `scrapers/zhiyu_scrapers/spiders/` 创建爬虫类
2. 实现数据解析逻辑
3. 配置 PushPipeline 推送数据

### 新增 LLM Provider

1. 实现 `LLMService` 接口
2. 添加 Provider 配置

---

## 常见问题

**Q: 启动失败，提示端口被占用**
```bash
# 检查端口占用
netstat -tlnp | grep <port>
```

**Q: JWT 认证失败**
```bash
# 确认 JWT_SECRET 环境变量已设置
# 生产环境禁止使用默认密钥
```

**Q: 爬虫采集不到数据**
- 检查目标网站是否有反爬机制
- 更换 User-Agent
- 增加代理池配置

---

## 版本历史

- **v1.0.0** (2026-03) - 首个正式版本
  - Spring Boot 3.2 + Spring Security 6
  - 多数据源爬虫采集
  - LLM 情感分析与风险评估
  - RBAC 权限管理
  - Docker 一键部署

---

## 贡献指南

1. Fork 本仓库
2. 创建 Feature 分支 (`git checkout -b feature/AmazingFeature`)
3. 提交代码 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 创建 Pull Request

---

## 许可证

本项目采用 [Apache License 2.0](LICENSE) 开源许可证。

---

<p align="center">
  <strong>智舆云 - 让舆情分析更简单</strong>
</p>
