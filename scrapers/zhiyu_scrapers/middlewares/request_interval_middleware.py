# -*- coding: utf-8 -*-
"""
智舆云 - 请求间隔中间件
借鉴 MediaCrawler 的固定间隔策略，更像人类行为
"""

import asyncio
import time
import logging
from typing import Dict, Optional

from scrapy import signals
from scrapy.http import Request, Response
from scrapy.spiders import Spider

logger = logging.getLogger(__name__)


class RequestIntervalManager:
    """
    请求间隔管理器
    使用固定间隔，而不是随机间隔（MediaCrawler 推荐）
    """

    def __init__(self, interval: float = 2.0):
        """
        Args:
            interval: 请求间隔（秒），默认 2 秒
        """
        self.interval = interval
        self.last_request_time: Dict[str, float] = {}  # 按 spider name 记录

    def wait_if_needed(self, spider_name: str) -> None:
        """如果距离上次请求时间过短，则等待"""
        current_time = time.time()
        last_time = self.last_request_time.get(spider_name, 0)
        elapsed = current_time - last_time

        if elapsed < self.interval:
            wait_time = self.interval - elapsed
            logger.debug(f"[RequestIntervalManager] Waiting {wait_time:.2f}s before next request")
            time.sleep(wait_time)

        self.last_request_time[spider_name] = time.time()


class RequestIntervalMiddleware:
    """
    Scrapy 请求间隔中间件
    控制请求频率，避免被封禁
    """

    def __init__(self, interval: float = 2.0, enabled: bool = True):
        self.interval = interval
        self.enabled = enabled
        self.manager = RequestIntervalManager(interval)

    @classmethod
    def from_crawler(cls, crawler):
        """从 Crawler 创建中间件"""
        settings = crawler.settings
        interval = settings.getfloat('REQUEST_INTERVAL', 2.0)
        enabled = settings.getbool('REQUEST_INTERVAL_ENABLED', True)

        middleware = cls(interval=interval, enabled=enabled)

        crawler.signals.connect(middleware.spider_opened, signal=signals.spider_opened)

        return middleware

    def spider_opened(self, spider):
        """爬虫启动"""
        logger.info(f"[RequestIntervalMiddleware] Enabled with interval={self.interval}s for {spider.name}")

    def process_request(self, request, spider):
        """处理请求，控制间隔"""
        if not self.enabled:
            return None

        # 检查是否跳过间隔控制（某些关键请求）
        if request.meta.get('skip_interval', False):
            return None

        self.manager.wait_if_needed(spider.name)

        return None

    def process_response(self, request, response, spider):
        """处理响应"""
        return response

    def process_exception(self, request, exception, spider):
        """处理异常"""
        return None


class AdaptiveIntervalMiddleware(RequestIntervalMiddleware):
    """
    自适应间隔中间件
    根据响应状态自动调整间隔
    """

    def __init__(self, interval: float = 2.0, enabled: bool = True):
        super().__init__(interval, enabled)
        self.base_interval = interval
        self.current_interval = interval
        self.error_count = 0
        self.max_interval = 60.0  # 最大间隔 60 秒

    def process_response(self, request, response, spider):
        """根据响应状态调整间隔"""
        if not self.enabled:
            return response

        # 成功响应
        if response.status == 200:
            self.error_count = 0
            self.current_interval = self.base_interval

        # 被限流或封禁
        elif response.status in [403, 429, 302]:
            self.error_count += 1
            # 指数退避
            self.current_interval = min(self.current_interval * 1.5, self.max_interval)
            logger.warning(f"[AdaptiveIntervalMiddleware] Rate limited, increasing interval to {self.current_interval:.1f}s")

        return response
