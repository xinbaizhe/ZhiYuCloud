# 智舆云 (ZhiYu Cloud)

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-17-green.svg)](https://adoptium.com)
[![Python](https://img.shields.io/badge/Python-3.10%2B-green.svg)](https://www.python.org)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Vue](https://img.shields.io/badge/Vue-3.x-green.svg)](https://vuejs.org)

> 基于 Java 监控引擎 + Python 爬虫 + 大模型分析的开源舆情监测系统
>
> 完整实现「数据采集 → 数据清洗 → 舆情分析 → 报告生成 → 告警推送 → 可视化」全流程
> 完整实现「数据采集 → 数据清洗 → 舆情分析 → 报告生成 → 告警推送 → 可视化」全流程

---

## 核心特性

| 特性 | 说明 |
|------|------|
| **多源采集** | Scrapy 分布式爬虫，支持新闻、微博、知乎、贴吧等平台 |
| **LLM 智能分析** | 支持 GPT-4o、文心一言、通义千问、ChatGLM3 |
| **实时告警** | 邮件、钉钉、企业微信多渠道推送 |
| **动态配置** | 配置中心热更新，无需重启服务 |
| **安全加固** | JWT 认证、登录限流、账户锁定、Prompt 注入防护 |
| **一键部署** | Docker Compose 编排，开箱即用 |

---

## 系统架构

```
前端展示层：Vue 3 + Element-Plus + ECharts
                │
                ▼
应用服务层：Spring Boot 3.2 + Spring Security + JWT + XXL-Job
  - 认证服务   - 爬虫调度   - 舆情分析   - 报告生成
                │
        ┌───────┼───────┐
        ▼       ▼       ▼
  数据存储层  消息队列   LLM服务
  - ES       RabbitMQ  GPT/文心/通义
  - MySQL     爬虫节点
  - Redis    Scrapy-Redis
```

---

## 技术栈

| 分类 | 技术 | 版本 |
|------|------|------|
| **后端框架** | Spring Boot + Spring Security | 3.2 / 6.x |
| **任务调度** | XXL-Job | 2.4 |
| **数据存储** | Elasticsearch + MySQL + Redis | 8.11 / 8.0 / 7.2 |
| **LLM 框架** | LangChain4j | 1.0 |
| **爬虫框架** | Scrapy + Scrapy-Redis | 2.11 / 0.7.3 |
| **前端框架** | Vue 3 + Element-Plus + ECharts | 3.x / 2.x / 5.4 |
| **容器化** | Docker + Docker Compose | 20.10+ / 2.0+ |

---

## 快速开始

### 环境要求

- JDK 17+ / Maven 3.8+
- Python 3.10+ / Node.js 18+
- Docker 20.10+ / Docker Compose 2.0+
- 推荐配置: 4核CPU / 8GB内存 / 100GB磁盘

### 方式一：Docker 一键部署（推荐）

```bash
# 克隆项目
git clone https://github.com/your-org/ZhiyuCloud.git
cd ZhiyuCloud

# 初始化并启动
chmod +x deploy/scripts/*.sh
./deploy/scripts/init.sh
cd deploy && docker-compose up -d

# 查看服务状态
docker-compose ps
```

### 方式二：本地开发

```bash
# 1. 后端启动
cd zhiyu-admin
mvn clean package -DskipTests
java -jar target/zhiyu-admin-1.0.0.jar

# 2. 前端启动
cd frontend
npm install
npm run dev

# 3. 爬虫启动
cd scrapers
pip install -r requirements.txt
scrapy crawl news_spider
```

### 方式三：直接运行 SQL 初始化数据库

```bash
mysql -u root -p < sql/sys_user.sql
mysql -u root -p < sql/sys_config.sql
mysql -u root -p < sql/security.sql
```

---

## 访问地址

| 服务 | 地址 | 默认账号 |
|------|------|----------|
| 前端界面 | http://localhost:80 | admin / Admin@123 |
| API 文档 | http://localhost:8080/doc.html | - |
| Nacos 控制台 | http://localhost:8848/nacos | nacos / nacos |
| Grafana 监控 | http://localhost:3000 | admin / admin123 |
| Kibana 日志 | http://localhost:5601 | - |

---

## 项目结构

```
ZhiyuCloud/
├── zhiyu-admin/                 # Spring Boot 主应用
│   └── src/main/java/com/zhiyu/
│       ├── controller/           # REST API 控制器
│       │   ├── CrawlerController.java   # 爬虫调度接口
│       │   ├── AuthController.java       # 认证接口
│       │   └── config/SysConfigController.java  # 配置接口
│       ├── service/             # 业务服务层
│       │   ├── impl/            # 服务实现
│       │   └── CrawlerService.java / SentimentService.java
│       ├── mapper/              # MyBatis Mapper
│       ├── entity/              # 实体类
│       ├── config/              # 配置类 (Security / Redis / ES)
│       ├── filter/              # 过滤器 (JWT / RateLimit)
│       └── exception/           # 全局异常处理
│
├── zhiyu-common/                # 公共模块
│   └── src/main/java/com/zhiyu/common/
│       ├── dto/                 # 数据传输对象
│       ├── result/              # 统一响应封装
│       └── exception/           # 业务异常
│
├── scrapers/                    # Python 爬虫
│   ├── spiders/                # 爬虫实现
│   ├── pipelines/              # 数据处理管道
│   ├── middlewares/            # 中间件
│   └── requirements.txt
│
├── frontend/                    # Vue 前端
│   ├── src/api/                # API 封装
│   ├── src/views/              # 页面组件
│   └── src/components/         # 公共组件
│
├── deploy/                      # 部署配置
│   ├── docker-compose/          # Docker 编排
│   └── scripts/                 # 部署脚本
│
├── sql/                         # 数据库脚本
│   ├── sys_user.sql            # 用户权限表
│   ├── sys_config.sql          # 系统配置表
│   └── security.sql            # 安全审计表
│
└── docs/                        # 文档
    └── architecture.md          # 架构设计文档
```

---

## 安全特性

| 特性 | 说明 |
|------|------|
| **JWT 认证** | Token 版本控制、IP 绑定、防篡改签名 |
| **登录保护** | 失败锁定 (5次/15分钟)、限流 (10次/分钟) |
| **API 限流** | 基于 IP 的分布式限流，防止 DDoS |
| **敏感数据** | 邮箱/手机号脱敏、密码加密存储 |
| **Prompt 防护** | XML 转义、注入模式检测、长度限制 |
| **审计日志** | 登录、操作、配置变更全记录 |

---

## 配置说明

### 环境变量

```bash
# 数据库
export MYSQL_PASSWORD=your_password
export REDIS_PASSWORD=your_password

# JWT 密钥 (生产环境必须设置)
export JWT_SECRET=your-256-bit-secret-key

# 大模型 API
export WENXIN_API_KEY=your_key
export WENXIN_SECRET_KEY=your_secret
export QWEN_API_KEY=your_key
export GPT_API_KEY=your_key

# 钉钉告警
export DINGTALK_WEBHOOK=your_webhook
```

### 大模型配置

```yaml
llm:
  default-provider: wenxin
  providers:
    wenxin:
      enabled: true
      api-key: ${WENXIN_API_KEY}
      secret-key: ${WENXIN_SECRET_KEY}
      model: ernie-4.0-8k
    qwen:
      enabled: true
      api-key: ${QWEN_API_KEY}
      model: qwen-turbo
    gpt:
      enabled: false
      api-key: ${GPT_API_KEY}
```

---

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
| GET | `/api/crawler/stats/{spiderName}` | 采集统计 |
| POST | `/api/crawler/push` | 接收爬虫数据 |

详细 API 文档请访问: http://localhost:8080/doc.html

---

## 扩展开发

### 新增数据源

1. 在 `scrapers/spiders/` 创建爬虫类，继承 `BaseSpider`
2. 实现 `parse` 方法，定义数据清洗规则
3. 在 `pipelines` 注册数据处理管道
4. 通过 `/api/crawler/start/{spiderName}` 启动

### 新增大模型

1. 实现 `LLMService` 接口
2. 添加 Provider 配置
3. 设置 `llm.default-provider` 切换

---

## 常见问题

**Q: 启动失败，提示端口被占用**
```bash
# 检查端口占用
netstat -tlnp | grep <port>
# 或修改 docker-compose.yml 中的端口映射
```

**Q: JWT 认证失败**
```bash
# 确认 JWT_SECRET 环境变量已设置
# 生产环境禁止使用默认密钥
```

**Q: LLM 调用失败**
- 检查 API 密钥配置
- 确认网络可访问对应服务商
- 查看 `llm.enabled` 是否为 `true`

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
  - 动态配置中心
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
