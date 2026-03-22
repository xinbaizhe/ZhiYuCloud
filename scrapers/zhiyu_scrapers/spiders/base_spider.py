# -*- coding: utf-8 -*-
"""
智舆云 - 爬虫基类
提供通用爬虫功能
"""

import hashlib
import json
import time
import logging
from datetime import datetime
from abc import ABC, abstractmethod
from typing import Optional, List, Dict, Any

import scrapy
from scrapy import signals
from scrapy.http import Request, Response
from scrapy_redis.spiders import RedisSpider

logger = logging.getLogger(__name__)


class BaseSpider(RedisSpider, ABC):
    """
    通用爬虫基类
    """

    # 爬虫名称 - 子类必须定义
    name = "base_spider"

    # 数据源类型: NEWS/WEIBO/ZHIHU/TIEBA
    source_type = "NEWS"

    # 爬虫实例ID (用于标识不同实例)
    instance_id = hashlib.md5(str(time.time()).encode()).hexdigest()[:8]

    # 爬虫状态
    spider_status = "RUNNING"

    # 统计数据
    stats = {
        "success_count": 0,
        "failed_count": 0,
        "start_time": None,
        "last_crawl_time": None,
    }

    # 允许的域名
    allowed_domains: List[str] = []

    # 起始URL列表
    start_urls: List[str] = []

    # Redis键
    redis_key_prefix = "zhiyu:spider:"

    def __init__(self, *args, **kwargs):
        super().__init__(*args, **kwargs)
        self.stats["start_time"] = datetime.now().isoformat()
        logger.info(f"爬虫初始化: {self.name}, instance_id: {self.instance_id}")

    @abstractmethod
    def parse(self, response: Response):
        """
        解析页面 - 子类必须实现
        """
        pass

    def make_requests_from_url(self, url: str) -> Request:
        """
        从URL构建请求
        """
        return scrapy.Request(
            url,
            callback=self.parse,
            errback=self.handle_error,
            meta={
                "spider_name": self.name,
                "instance_id": self.instance_id,
                "retry_count": 0,
            },
            headers=self.get_headers()
        )

    def get_headers(self) -> Dict[str, str]:
        """
        获取请求头
        """
        return {
            "User-Agent": self.settings.get("USER_AGENT", "Mozilla/5.0"),
            "Accept": "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8",
            "Accept-Language": "zh-CN,zh;q=0.9,en;q=0.8",
            "Accept-Encoding": "gzip, deflate",
            "Connection": "keep-alive",
        }

    def handle_error(self, failure):
        """
        处理请求错误
        """
        request = failure.request
        logger.warning(f"请求失败: {request.url}, error: {failure.value}")

        # 标记失败
        self.stats["failed_count"] += 1

        # 重试逻辑
        retry_count = request.meta.get("retry_count", 0)
        max_retries = self.settings.getint("RETRY_TIMES", 3)

        if retry_count < max_retries:
            request.meta["retry_count"] = retry_count + 1
            yield request

    def update_heartbeat(self):
        """
        更新心跳
        """
        heartbeat_data = {
            "spider_name": self.name,
            "instance_id": self.instance_id,
            "status": self.spider_status,
            "stats": self.stats,
            "timestamp": datetime.now().isoformat(),
        }

        # 发送到Redis
        try:
            self.server.hset(
                f"{self.redis_key_prefix}heartbeat:{self.name}",
                mapping=heartbeat_data
            )
            self.server.expire(f"{self.redis_key_prefix}heartbeat:{self.name}", 120)
        except Exception as e:
            logger.error(f"更新心跳失败: {e}")

    def save_stats(self):
        """
        保存统计信息到Redis
        """
        try:
            stats_key = f"{self.redis_key_prefix}stats:{self.name}"
            self.server.hset(stats_key, mapping={
                "success": self.stats["success_count"],
                "failed": self.stats["failed_count"],
                "last_crawl": datetime.now().isoformat(),
            })
        except Exception as e:
            logger.error(f"保存统计失败: {e}")

    @classmethod
    def from_crawler(cls, crawler, *args, **kwargs):
        """
        从Crawler创建Spider
        """
        spider = super().from_crawler(crawler, *args, **kwargs)

        # 连接Redis
        spider.server = spider.settings.get("REDIS_URL")
        if isinstance(spider.server, str):
            import redis
            spider.server = redis.from_url(spider.server)

        # 注册信号
        crawler.signals.connect(spider.spider_opened, signal=signals.spider_opened)
        crawler.signals.connect(spider.spider_closed, signal=signals.spider_closed)

        return spider

    def spider_opened(self, spider):
        """
        爬虫启动时的处理
        """
        logger.info(f"爬虫启动: {self.name}")

    def spider_closed(self, spider, reason: str):
        """
        爬虫关闭时的处理
        """
        logger.info(f"爬虫关闭: {self.name}, reason: {reason}")
        self.spider_status = "STOPPED"
        self.save_stats()

    def generate_item_id(self, url: str, title: str = "") -> str:
        """
        生成唯一ID
        基于URL和标题的hash
        """
        unique_str = f"{url}:{title}:{self.source_type}"
        return hashlib.sha256(unique_str.encode()).hexdigest()[:32]

    def parse_date(self, date_str: str) -> Optional[str]:
        """
        解析日期字符串
        """
        if not date_str:
            return None

        try:
            # 尝试多种日期格式
            from dateutil import parser
            dt = parser.parse(date_str)
            return dt.strftime("%Y-%m-%d %H:%M:%S")
        except Exception:
            return date_str
