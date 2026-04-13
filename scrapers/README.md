# 智舆云爬虫 (ZhiyuCloud Scrapers)

> 基于 Scrapy + Scrapy-Redis 的分布式舆情数据采集系统

---

## 功能特性

- **多源采集**：支持新闻、微博、知乎、贴吧等多个数据源
- **分布式架构**：基于 Scrapy-Redis 实现分布式爬虫
- **数据清洗**：自动清洗 HTML、去除广告、提取正文
- **智能去重**：基于 Redis 的布隆过滤器实现高效去重
- **实时推送**：采集数据实时推送到 Java 后端
- **心跳监控**：爬虫状态实时同步到管理平台

---

## 环境要求

- Python 3.10+
- Redis 6.0+
- Java 后端（端口 8080）

---

## 快速开始

### 1. 创建虚拟环境

```bash
# 创建虚拟环境
python -m venv venv

# 激活虚拟环境
# Linux/Mac:
source venv/bin/activate

# Windows:
venv\Scripts\activate

# 安装依赖
pip install -r requirements.txt
```

### 2. 配置

在 `scrapy.cfg` 或环境变量中配置：

```bash
# Java 后端地址
export JAVA_API_BASE_URL=http://localhost:8080

# 推送接口
export CRAWLER_PUSH_ENDPOINT=/api/crawler/push

# Redis 连接
export REDIS_URL=redis://localhost:6379/0

# API 密钥（可选）
export CRAWLER_API_KEY=your_api_key
```

### 3. 启动 Redis

```bash
redis-server
```

### 4. 运行爬虫

```bash
# 采集新闻
scrapy crawl news_spider

# 采集微博
scrapy crawl weibo_spider

# 采集知乎
scrapy crawl zhihu_spider

# 采集贴吧
scrapy crawl tieba_spider
```

---

## 项目结构

```
scrapers/
├── scrapy.cfg                    # Scrapy 配置
├── requirements.txt               # Python 依赖
├── README.md                      # 本文档
└── zhiyu_scrapers/               # 爬虫主目录
    ├── __init__.py
    ├── items.py                  # 数据项定义
    ├── middlewares.py            # 中间件
    ├── settings.py               # 爬虫设置
    ├── pipelines/                # 数据处理管道
    │   ├── __init__.py
    │   ├── data_cleaner.py       # 数据清洗
    │   ├── dedupe_pipeline.py    # 去重
    │   └── push_pipeline.py      # 推送到后端
    └── spiders/                  # 爬虫实现
        ├── __init__.py
        ├── base_spider.py        # 基类
        └── news_spider.py        # 新闻爬虫
```

---

## 数据推送

爬虫采集的数据通过 `PushPipeline` 实时推送到 Java 后端：

```
POST /api/crawler/push
Content-Type: application/json

{
  "source": "NEWS",
  "spiderName": "news_spider",
  "batchId": "uuid",
  "data": [
    {
      "id": "unique_id",
      "title": "新闻标题",
      "summary": "内容摘要",
      "url": "https://...",
      "sourceSite": "来源网站",
      "publishTime": "2026-03-23 10:00:00",
      "author": "作者",
      "keywords": ["关键词1", "关键词2"],
      "cleanContent": "清洗后的正文"
    }
  ],
  "pushTime": "2026-03-23 10:00:00"
}
```

---

## 爬虫列表

| 爬虫 | 数据源 | 说明 |
|------|--------|------|
| news_spider | 新闻网站 | 采集主流新闻媒体 |
| weibo_spider | 微博 | 采集微博热搜榜单 |
| zhihu_spider | 知乎 | 采集知乎热榜问答 |
| tieba_spider | 贴吧 | 采集百度贴吧 |

## 运行示例

```bash
# 采集微博热搜
scrapy crawl weibo_spider

# 采集知乎热榜
scrapy crawl zhihu_spider

# 采集新闻网站
scrapy crawl news_spider

# 采集贴吧
scrapy crawl tieba_spider
```

---

## API 接口

### 启动爬虫
```
POST /api/crawler/start/{spiderName}
```

### 停止爬虫
```
POST /api/crawler/stop/{spiderName}
```

### 查询状态
```
GET /api/crawler/status/{spiderName}
```

### 爬虫心跳
```
POST /api/crawler/heartbeat/{spiderName}
```

---

## 性能调优

在 `scrapy.cfg` 中调整：

```ini
# 并发请求数
CONCURRENT_REQUESTS = 16

# 下载延迟（秒）
DOWNLOAD_DELAY = 0.5

# 自动限速
AUTOTHROTTLE_ENABLED = True
AUTOTHROTTLE_START_DELAY = 0.5
AUTOTHROTTLE_MAX_DELAY = 10
```

---

## 常见问题

**Q: 爬虫启动失败，提示 Redis 连接错误**
```bash
# 检查 Redis 是否运行
redis-cli ping
# 应返回 PONG
```

**Q: 数据推送失败**
```bash
# 检查 Java 后端是否运行
curl http://localhost:8080/api/crawler/push
# 应返回 JSON 响应
```

**Q: 采集不到数据**
- 检查目标网站是否有反爬机制
- 更换 User-Agent
- 增加代理池配置
