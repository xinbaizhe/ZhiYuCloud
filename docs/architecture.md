# 智舆云 (ZhiYu Cloud) 系统架构设计

> 本文档定义了智舆云系统的完整技术架构，包括核心组件、数据流、安全设计、部署方案。

---

## 1. 系统概述

### 1.1 项目定位

智舆云是一款面向企业级用户的**开源舆情监测分析平台**，基于 Java 监控引擎 + Python 爬虫 + 大模型分析构建，实现「数据采集 → 数据清洗 → 舆情分析 → 报告生成 → 告警推送 → 可视化」全流程闭环。

### 1.2 核心能力

| 能力 | 说明 |
|------|------|
| **多源采集** | Scrapy 分布式爬虫，支持新闻、微博、知乎、贴吧等平台 |
| **LLM 分析** | GPT-4o、文心一言、通义千问、ChatGLM3 多模型集成 |
| **实时告警** | 邮件、钉钉、企业微信多渠道推送 |
| **安全加固** | JWT 认证、登录限流、账户锁定、Prompt 注入防护 |
| **动态配置** | Nacos 配置中心热更新，无需重启服务 |

---

## 2. 系统架构图

### 2.1 整体架构

```mermaid
graph TB
    subgraph 前端展示层["前端展示层"]
        FE["Vue 3 + Element-Plus"]
        ECharts["ECharts 5.4 可视化"]
        Dashboard["监控大屏"]
        Query["舆情查询"]
        Report["报告管理"]
        Alert["告警配置"]
    end

    subgraph 应用服务层["应用服务层 (Spring Boot 3.2)"]
        Admin["zhiyu-admin<br/>主应用"]
        XXLJob["XXL-Job 2.4<br/>任务调度"]
        Nacos["Nacos 2.2<br/>配置中心"]
        Feign["OpenFeign<br/>服务调用"]
        Security["Spring Security 6<br/>安全认证"]
        RateLimit["RateLimit Filter<br/>限流"]
    end

    subgraph 分析引擎层["分析引擎层 (LangChain4j 1.0)"]
        LangChain4j["LangChain4j<br/>LLM 框架"]
        Wenxin["文心一言 API"]
        Qwen["通义千问 API"]
        GPT4["GPT-4o API"]
        ChatGLM["ChatGLM3 API"]
    end

    subgraph 数据存储层["数据存储层"]
        ES["Elasticsearch 8.11<br/>舆情数据"]
        MongoDB["MongoDB 6.0<br/>原始数据"]
        MySQL["MySQL 8.0<br/>业务配置"]
        Redis["Redis 7.2<br/>缓存/队列"]
    end

    subgraph 数据采集层["数据采集层 (Python)"]
        Scrapy["Scrapy 2.11"]
        ScrapyRedis["Scrapy-Redis<br/>分布式爬虫"]
        ProxyPool["ProxyPool<br/>代理池"]
        NewsSpider["新闻爬虫"]
        WeiboSpider["微博爬虫"]
        ZhihuSpider["知乎爬虫"]
    end

    FE --> Admin
    Dashboard --> ECharts
    Query --> Admin
    Report --> Admin
    Alert --> Admin

    Admin --> XXLJob
    Admin --> Nacos
    Admin --> Security
    Admin --> RateLimit

    Admin --> LangChain4j
    LangChain4j --> Wenxin
    LangChain4j --> Qwen
    LangChain4j --> GPT4
    LangChain4j --> ChatGLM

    Admin --> ES
    Admin --> MongoDB
    Admin --> MySQL
    Admin --> Redis

    XXLJob --> Scrapy
    XXLJob --> ScrapyRedis
    XXLJob --> NewsSpider
    XXLJob --> WeiboSpider
    XXLJob --> ZhihuSpider

    ScrapyRedis --> ProxyPool
    NewsSpider --> ES
    WeiboSpider --> ES
    ZhihuSpider --> ES
    NewsSpider --> MongoDB
    WeiboSpider --> MongoDB
    ZhihuSpider --> MongoDB
```

### 2.2 数据流架构

```mermaid
flowchart LR
    subgraph 采集["数据采集"]
        S1[新闻网站]
        S2[微博]
        S3[知乎]
        S4[贴吧]
    end

    subgraph 处理["数据处理"]
        C[Scrapy 爬虫]
        P1[数据清洗]
        P2[去重过滤]
        P3[格式标准化]
    end

    subgraph 存储["数据存储"]
        E[Elasticsearch]
        M[MongoDB]
        R[Redis]
    end

    subgraph 分析["舆情分析"]
        AI[LLM 分析]
        SA[情感分析]
        TE[主题提取]
        RA[风险评估]
    end

    subgraph 应用["应用服务"]
        API[REST API]
        RP[报告生成]
        AL[告警推送]
    end

    S1 & S2 & S3 & S4 --> C
    C --> P1 --> P2 --> P3
    P3 --> E
    P3 --> M
    P3 --> R

    E --> AI
    AI --> SA
    AI --> TE
    AI --> RA

    SA --> API
    TE --> API
    RA --> API

    API --> RP
    RA --> AL
```

### 2.3 模块依赖关系

```mermaid
graph TD
    A["zhiyu-common<br/>公共模块"] --> B["zhiyu-admin<br/>Spring Boot 主应用"]
    A --> C["zhiyu-analysis<br/>LLM 分析模块"]
    A --> D["zhiyu-crawler-monitor<br/>爬虫监控"]

    B --> C
    B --> D

    D --> F["Python 爬虫集群"]
    F --> G["Scrapy-Redis"]
    G --> H["ProxyPool"]

    C --> I["LangChain4j"]
    I --> J["文心一言 API"]
    I --> K["通义千问 API"]
    I --> L["GPT-4o API"]
    I --> M["ChatGLM3 API"]
```

---

## 3. 技术选型

### 3.1 核心技术栈

| 分类 | 组件 | 版本 | 说明 |
|------|------|------|------|
| **后端框架** | Spring Boot | 3.2.5 | Java 主框架 |
| **安全框架** | Spring Security | 6.x | 认证授权 |
| **任务调度** | XXL-Job | 2.4.x | 分布式任务调度 |
| **配置中心** | Nacos | 2.2.x | 配置管理+服务发现 |
| **ORM** | MyBatis-Plus | 3.5.x | CRUD 增强 |
| **LLM 框架** | LangChain4j | 1.0.x | Java LLM 开发框架 |
| **API 文档** | Knife4j | 4.3.x | Swagger 增强 |
| **搜索引擎** | Elasticsearch | 8.11.x | 全文检索 |
| **文档数据库** | MongoDB | 6.0.x | 非结构化存储 |
| **关系数据库** | MySQL | 8.0.x | 业务配置 |
| **缓存/队列** | Redis | 7.2.x | 缓存+消息队列 |
| **爬虫框架** | Scrapy | 2.11.x | Python 爬虫 |
| **分布式爬虫** | Scrapy-Redis | 0.7.x | 分布式扩展 |
| **前端框架** | Vue 3 + Element-Plus | 3.x / 2.x | Admin 模板 |
| **图表库** | ECharts | 5.4.x | 可视化图表 |
| **监控** | Prometheus + Grafana | 2.45.x / 10.x | 指标采集与展示 |
| **日志** | ELK Stack | 8.11.x | 日志管理 |

### 3.2 版本选型依据

| 技术 | 版本选择 | 原因 |
|------|----------|------|
| Java | 17+ | Spring Boot 3.2 要求，支持虚拟线程 |
| Spring Boot | 3.2.5 | 稳定版，支持 Spring Security 6 |
| Elasticsearch | 8.11 | Java 17 支持，Vector Search，安全性增强 |
| MySQL | 8.0 | Window Functions、CTE 等新特性 |
| Python | 3.10+ | Scrapy 2.11 要求 |

---

## 4. 核心模块设计

### 4.1 数据采集层 (Python)

```
职责：全网多源舆情数据采集
技术：Scrapy + Scrapy-Redis + ProxyPool

核心功能：
  ✅ 多源爬虫：新闻、微博、知乎、贴吧
  ✅ 反爬策略：UA 轮换、IP 代理、请求限速
  ✅ 数据清洗：编码检测、分词、敏感词过滤
  ✅ 去重机制：基于 URL + 内容的 Redis 去重
  ✅ 分布式采集：Scrapy-Redis 集群模式
```

### 4.2 数据存储层

```
职责：多类型数据存储与检索
技术：ES + MongoDB + MySQL + Redis

存储策略：
  📦 Elasticsearch：舆情文本（标题、内容、来源、时间、情感等）
  📦 MongoDB：原始 HTML、页面快照
  📦 MySQL：系统配置、用户数据、告警规则
  📦 Redis：热点缓存、任务队列、去重集合
```

### 4.3 分析引擎层 (LangChain4j)

```
职责：LLM 驱动的舆情分析
技术：LangChain4j + 多 Provider

分析能力：
  🔍 情感分析：POSITIVE / NEGATIVE / NEUTRAL + 强度分
  🔍 主题提取：核心主题、相关实体、传播路径
  🔍 风险评估：LOW / MEDIUM / HIGH + 风险点 + 建议
  🔍 报告生成：结构化 Markdown 报告
```

### 4.4 应用服务层 (Spring Boot)

```
职责：业务逻辑与 API 服务
技术：Spring Boot + XXL-Job + Nacos

核心能力：
  🚀 爬虫调度：启动 / 停止 / 监控爬虫
  🚀 任务编排：定时采集、批量分析
  🚀 配置管理：Nacos 热更新配置
  🚀 告警推送：邮件 / 钉钉 / 微信通知
```

### 4.5 前端展示层 (Vue 3)

```
职责：可视化与用户交互
技术：Vue 3 + Vite + Element-Plus + ECharts + Pinia + Vue Router

核心页面：
  📊 监控大屏：实时数据、情感分布、热点话题、全屏模式
  📊 舆情分析：多条件筛选、数据列表、情感标签
  📊 用户管理：用户 CRUD、角色分配、密码重置
  📊 角色管理：角色 CRUD、权限树形分配
  📊 菜单管理：菜单树形结构、权限配置
  📊 登录页：JWT 认证、登录锁定、错误提示

主题支持：
  🎨 深色/浅色主题切换，localStorage 持久化
  🎨 Element Plus 全组件深色主题适配
```

---

## 5. 安全设计

### 5.1 认证授权

```
Spring Security 6 + JWT
  🔐 用户认证：用户名 / 密码 + JWT Token
  🔐 权限控制：RBAC 模型（角色：SUPER_ADMIN / ADMIN / USER）
  🔐 Token 安全：版本控制、IP 绑定、防篡改签名
```

### 5.2 登录保护

```
账户锁定：
  - 连续 5 次登录失败，锁定 15 分钟
  - 失败计数基于 Redis，分布式共享

限流策略：
  - 登录接口：10 次 / 分钟 / IP
  - 普通 API：100 次 / 分钟 / IP
```

### 5.3 API 安全

```
JWT 认证过滤器：
  - Token 黑名单（登出后加入黑名单）
  - Token 版本校验（密码修改后版本递增）

RateLimit 过滤器：
  - 基于 IP 的分布式限流
  - 滑动窗口算法
```

### 5.4 LLM 安全 (Prompt 防护)

```
Prompt 注入防护：
  - XML 转义：用户输入强制转义 < > & " '
  - 注入检测：正则匹配可疑模式（ignore、disregard、system prompt 等）
  - 长度限制：最大 4000 字符，防止长度攻击
  - 缓存隔离：使用 hash 作为缓存键，不存储原文
```

---

## 6. 高可用设计

### 6.1 集群部署架构

```mermaid
graph TB
    subgraph 负载层
        Nginx["Nginx<br/>负载均衡"]
    end

    subgraph Java集群["Java 应用集群"]
        J1["zhiyu-admin 节点1"]
        J2["zhiyu-admin 节点2"]
        J3["zhiyu-admin 节点3"]
    end

    subgraph 数据集群["数据存储集群"]
        ES1["ES 节点1"]
        ES2["ES 节点2"]
        ES3["ES 节点3"]
        R1["Redis 主"]
        R2["Redis 从"]
    end

    Nginx --> J1
    Nginx --> J2
    Nginx --> J3

    J1 & J2 & J3 --> ES1 & ES2 & ES3
    J1 & J2 & J3 --> R1
    R1 --> R2
```

### 6.2 多级缓存策略

```
L1: Redis 缓存热点舆情数据 (TTL=5分钟)
L2: 本地 Caffeine 缓存 (TTL=30秒)

缓存失效：写时失效 + TTL 过期
```

### 6.3 异步处理

```
大模型分析：Spring Async + ThreadPoolTaskExecutor
  - 核心线程数：8
  - 最大线程数：16
  - 队列容量：1000
  - 拒绝策略：CallerRunsPolicy
```

---

## 7. 运维监控

### 7.1 监控体系

```mermaid
flowchart TD
    subgraph 采集层
        JMX["JMX Exporter"]
        Node["Node Exporter"]
        Cadvisor["cAdvisor"]
    end

    subgraph 存储层
        Prometheus["Prometheus"]
    end

    subgraph 展示层
        Grafana["Grafana"]
        Alert["AlertManager"]
    end

    JMX --> Prometheus
    Node --> Prometheus
    Cadvisor --> Prometheus

    Prometheus --> Grafana
    Prometheus --> Alert
```

### 7.2 日志管理

```
ELK Stack
  - Filebeat: 日志采集
  - Logstash: 日志解析
  - Elasticsearch: 日志存储
  - Kibana: 日志查看
```

### 7.3 关键监控指标

| 指标类型 | 监控项 |
|----------|--------|
| JVM | CPU、内存、GC、线程数 |
| HTTP | QPS、延迟、错误率 |
| LLM | 请求次数、Token 消耗、延迟 |
| 爬虫 | 采集量、成功率、心跳状态 |
| Redis | 连接数、内存使用、命中率 |

---

## 8. 扩展性设计

### 8.1 爬虫插件化

```
新增数据源：
  1. 继承 BaseSpider 抽象类
  2. 实现 parse 方法
  3. 注册到爬虫工厂
  4. 配置 XXL-Job 调度任务
```

### 8.2 LLM 扩展

```
新增大模型：
  1. 实现 LLMProvider 接口
  2. 实现 chat、analyzeSentiment 等方法
  3. 注册为 Spring Bean
  4. 在配置文件中启用
```

---

## 9. 成本优化

### 9.1 LLM API 成本优化

```
1. 缓存重复分析结果
   - 基于文本 SHA-256 hash 去重
   - Redis 存储分析结果（TTL=5分钟）

2. 批量调用
   - 积攒多条数据后批量分析
   - 降低 API 调用次数

3. 模型选择策略
   - 简单分析用轻量模型（qwen-turbo）
   - 复杂分析用高端模型（ernie-4.0）
```

### 9.2 存储成本优化

```
1. 数据分层
   - 热数据：ES SSD 存储
   - 冷数据：ES HDD 存储
   - 历史数据：归档到 OSS

2. 去重存储
   - URL 去重（Redis BloomFilter）
   - 内容相似度去重
```

---

## 10. 技术指标

| 指标 | 目标值 | 说明 |
|------|--------|------|
| 采集量 | 10万+ / 天 | 4 个数据源 |
| API 响应 | <200ms | 95 分位 |
| LLM 分析 | <5s / 条 | 并发 10 |
| 系统可用性 | 99.9% | 集群部署 |
| 数据延迟 | <5min | 采集到展示 |

---

## 11. 项目结构

```
ZhiyuCloud/
├── zhiyu-admin/                    # Spring Boot 主应用
│   └── src/main/java/com/zhiyu/
│       ├── controller/              # REST API 控制器
│       │   ├── AuthController.java
│       │   ├── CrawlerController.java
│       │   └── config/SysConfigController.java
│       ├── service/                 # 业务服务层
│       │   ├── impl/
│       │   ├── CrawlerService.java
│       │   ├── SentimentService.java
│       │   └── LLMService.java
│       ├── config/                  # 配置类
│       │   ├── SecurityConfig.java
│       │   ├── RedisConfig.java
│       │   ├── ElasticsearchConfig.java
│       │   └── XXLJobConfig.java
│       ├── filter/                  # 过滤器
│       │   ├── JwtAuthenticationFilter.java
│       │   └── RateLimitFilter.java
│       └── mapper/                  # MyBatis Mapper
│
├── zhiyu-common/                    # 公共模块
│   └── src/main/java/com/zhiyu/common/
│       ├── dto/                     # 数据传输对象
│       ├── result/                   # 统一响应封装
│       └── exception/                # 业务异常
│
├── zhiyu-analysis/                  # LLM 分析模块
│   └── src/main/java/com/zhiyu/llm/
│       ├── provider/                 # LLM Provider 接口
│       │   └── dto/
│       │       ├── ChatRequest.java
│       │       └── ChatResponse.java
│       └── impl/                    # 具体实现
│           ├── WenxinProvider.java
│           ├── QwenProvider.java
│           └── GPTProvider.java
│
├── scrapers/                        # Python 爬虫
│   ├── spiders/
│   ├── pipelines/
│   └── requirements.txt
│
├── frontend/                        # Vue 前端
│   ├── src/
│   │   ├── api/                       # API 接口封装
│   │   │   ├── auth.js               # 认证接口
│   │   │   └── system.js             # 系统管理接口
│   │   ├── assets/                    # 资源文件
│   │   ├── router/                    # Vue Router 配置
│   │   ├── stores/                    # Pinia 状态管理
│   │   │   └── auth.js               # 认证状态
│   │   ├── styles/                    # 全局样式
│   │   │   └── global.css            # CSS 变量 + Element Plus 主题
│   │   ├── views/                     # 页面组件
│   │   │   ├── Login.vue             # 登录页
│   │   │   ├── Layout.vue            # 主布局
│   │   │   ├── dashboard/           # 控制台
│   │   │   ├── admin/                # 系统管理
│   │   │   │   ├── user/            # 用户管理
│   │   │   │   ├── role/            # 角色管理
│   │   │   │   └── menu/            # 菜单管理
│   │   │   └── sentiment/           # 舆情分析
│   │   ├── App.vue                    # 根组件
│   │   └── main.js                    # 入口文件
│   └── package.json
│
├── deploy/                          # 部署配置
│   ├── docker-compose/
│   └── scripts/
│
├── sql/                             # 数据库脚本
│   ├── sys_user.sql                # 用户权限表
│   ├── sys_config.sql              # 系统配置表
│   └── security.sql                 # 安全审计表
│
└── docs/
    └── architecture.md              # 本文档
```
