# -*- coding: utf-8 -*-
"""
Scrapy settings for zhiyu_scrapers project.
借鉴 MediaCrawler 的最佳实践优化
"""

from urllib.parse import quote

# Redis password (URL encoded if contains special characters)
RAW_PASSWORD = '*&reDilI^6$8#@df#'
ENCODED_PASSWORD = quote(RAW_PASSWORD, safe='')

BOT_NAME = 'zhiyu_scrapers'
SPIDER_MODULES = ['zhiyu_scrapers.spiders']
NEWSPIDER_MODULE = 'zhiyu_scrapers.spiders'
ROBOTSTXT_OBEY = False

# Redis Scheduler
SCHEDULER = "scrapy_redis.scheduler.Scheduler"
DUPEFILTER_CLASS = "scrapy_redis.dupefilter.RFPDupeFilter"
REDIS_URL = f"redis://:{ENCODED_PASSWORD}@10.111.5.132:6379/6"
SCHEDULER_QUEUE_CLASS = "scrapy_redis.queue.PriorityQueue"
SCHEDULER_PERSIST = True

# ========== 请求频率控制 ==========
# 参考 MediaCrawler: 使用固定间隔而不是随机间隔，更像人类行为
REQUEST_INTERVAL = 2.0  # 请求间隔（秒）
REQUEST_INTERVAL_ENABLED = True

# Request
CONCURRENT_REQUESTS = 4  # 降低并发，减少被封风险
DOWNLOAD_DELAY = 2.0
AUTOTHROTTLE_ENABLED = True
AUTOTHROTTLE_START_DELAY = 1.0
AUTOTHROTTLE_MAX_DELAY = 30
AUTOTHROTTLE_TARGET_CONCURRENCY = 2
COOKIES_ENABLED = False
RETRY_TIMES = 3
DOWNLOAD_TIMEOUT = 30

# ========== 代理池配置 ==========
ENABLE_IP_PROXY = False  # 是否启用代理池
IP_PROXY_POOL_COUNT = 10  # 代理池大小
IP_PROXY_PROVIDER = "free"  # 代理提供商: free/kuaidaili/wandou

# ========== Cookie 配置 ==========
COOKIE_FILE = "cookies"  # Cookie 存储目录

# User Agent
USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"

# Log
LOG_LEVEL = 'INFO'
LOG_FORMAT = '%(asctime)s [%(name)s] %(levelname)s: %(message)s'

# Pipeline (priority: lower = first)
ITEM_PIPELINES = {
    'zhiyu_scrapers.pipelines.data_cleaner.DataCleanerPipeline': 100,
    'zhiyu_scrapers.pipelines.dedupe_pipeline.DedupePipeline': 200,
    'zhiyu_scrapers.pipelines.push_pipeline.PushPipeline': 300,
}

# Middleware (Scrapy 会自动加载)
DOWNLOADER_MIDDLEWARES = {
    'zhiyu_scrapers.middlewares.request_interval_middleware.RequestIntervalMiddleware': 543,
    'zhiyu_scrapers.middlewares.cookie_middleware.CookieMiddleware': 544,
}
