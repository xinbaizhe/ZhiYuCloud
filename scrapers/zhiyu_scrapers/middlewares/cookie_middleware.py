# -*- coding: utf-8 -*-
"""
智舆云 - Cookie 管理中间件
自动管理登录 Cookie，定期刷新
"""

import json
import logging
import os
import time
from typing import Dict, Optional

import requests
from scrapy import signals
from scrapy.http import Response
from scrapy.spiders import Spider

logger = logging.getLogger(__name__)


class CookieManager:
    """
    Cookie 管理器
    支持 Cookie 存储、加载、自动刷新
    """

    def __init__(self, cookie_file: str = "cookies.json"):
        self.cookie_file = cookie_file
        self.cookies: Dict[str, str] = {}
        self.last_refresh: float = 0
        self.refresh_interval: int = 3600  # 1小时刷新一次

    def load(self) -> Dict[str, str]:
        """从文件加载 Cookie"""
        if os.path.exists(self.cookie_file):
            try:
                with open(self.cookie_file, 'r', encoding='utf-8') as f:
                    data = json.load(f)
                    self.cookies = data.get('cookies', {})
                    self.last_refresh = data.get('last_refresh', 0)
                    logger.info(f"[CookieManager] Loaded {len(self.cookies)} cookies from {self.cookie_file}")
            except Exception as e:
                logger.error(f"[CookieManager] Failed to load cookies: {e}")
        return self.cookies

    def save(self) -> None:
        """保存 Cookie 到文件"""
        try:
            with open(self.cookie_file, 'w', encoding='utf-8') as f:
                json.dump({
                    'cookies': self.cookies,
                    'last_refresh': self.last_refresh
                }, f, ensure_ascii=False, indent=2)
            logger.info(f"[CookieManager] Saved {len(self.cookies)} cookies to {self.cookie_file}")
        except Exception as e:
            logger.error(f"[CookieManager] Failed to save cookies: {e}")

    def update(self, cookies: Dict[str, str]) -> None:
        """更新 Cookie"""
        self.cookies = cookies
        self.last_refresh = time.time()
        self.save()

    def is_expired(self) -> bool:
        """检查是否需要刷新"""
        return (time.time() - self.last_refresh) > self.refresh_interval

    def to_dict(self) -> Dict[str, str]:
        """转换为字典格式"""
        return self.cookies.copy()

    def to_str(self) -> str:
        """转换为字符串格式（name=value; name2=value2）"""
        return '; '.join([f"{k}={v}" for k, v in self.cookies.items()])


class WeiboCookieManager(CookieManager):
    """
    微博 Cookie 管理器
    支持扫码登录和 Cookie 刷新
    """

    def __init__(self, cookie_file: str = "cookies/weibo_cookies.json"):
        super().__init__(cookie_file)
        self.refresh_interval = 7200  # 2小时刷新

    async def refresh_by_qrcode(self, browser_context=None) -> bool:
        """
        通过扫码刷新 Cookie（需要 Playwright）
        """
        # 实现扫码登录逻辑
        # 1. 生成二维码
        # 2. 等待用户扫码
        # 3. 获取登录状态
        # 4. 保存新 Cookie
        logger.info("[WeiboCookieManager] QR code refresh not implemented, please manually update cookies")
        return False

    def refresh_by_cookies(self, cookies_str: str) -> bool:
        """
        通过 Cookie 字符串刷新
        cookies_str: cookie1=value1; cookie2=value2; ...
        """
        try:
            new_cookies = {}
            for item in cookies_str.split(';'):
                item = item.strip()
                if '=' in item:
                    name, value = item.split('=', 1)
                    new_cookies[name.strip()] = value.strip()

            if new_cookies:
                self.update(new_cookies)
                logger.info(f"[WeiboCookieManager] Updated {len(new_cookies)} cookies")
                return True
        except Exception as e:
            logger.error(f"[WeiboCookieManager] Failed to parse cookies: {e}")
        return False


class DouyinCookieManager(CookieManager):
    """
    抖音 Cookie 管理器
    """

    def __init__(self, cookie_file: str = "cookies/douyin_cookies.json"):
        super().__init__(cookie_file)
        self.refresh_interval = 3600  # 1小时刷新


class CookieMiddleware:
    """
    Scrapy Cookie 中间件
    自动为请求添加 Cookie
    """

    def __init__(self, cookie_managers: Dict[str, CookieManager]):
        self.cookie_managers = cookie_managers
        self.enabled = True

    @classmethod
    def from_crawler(cls, crawler):
        """从 Crawler 创建中间件"""
        # 初始化各平台 Cookie 管理器
        cookie_managers = {
            'weibo': WeiboCookieManager(),
            'douyin': DouyinCookieManager(),
        }

        # 加载 Cookie
        for manager in cookie_managers.values():
            manager.load()

        middleware = cls(cookie_managers)

        # 连接信号
        crawler.signals.connect(middleware.spider_closed, signal=signals.spider_closed)

        return middleware

    def process_request(self, request, spider):
        """为请求添加 Cookie"""
        if not self.enabled:
            return None

        # 根据 spider 类型选择 Cookie 管理器
        cookie_manager = None
        if 'weibo' in spider.name:
            cookie_manager = self.cookie_managers.get('weibo')
        elif 'douyin' in spider.name:
            cookie_manager = self.cookie_managers.get('douyin')

        if cookie_manager and cookie_manager.cookies:
            # 检查是否需要刷新
            if cookie_manager.is_expired():
                logger.info(f"[CookieMiddleware] Cookies expired for {spider.name}, consider refreshing")

            # 添加 Cookie 到请求头
            cookie_str = cookie_manager.to_str()
            if cookie_str:
                request.headers['Cookie'] = cookie_str
                logger.debug(f"[CookieMiddleware] Added cookies for {spider.name}")

        return None

    def process_response(self, request, response, spider):
        """处理响应，检查 Cookie 是否有效"""
        # 检查是否被拦截（Cookie 失效）
        if response.status in [302, 403]:
            if 'weibo' in spider.name and 'login' in response.url.lower():
                logger.warning(f"[CookieMiddleware] Weibo cookies may be invalid, please refresh")

        return response

    def spider_closed(self, spider):
        """爬虫关闭时保存 Cookie"""
        for name, manager in self.cookie_managers.items():
            if manager.cookies:
                manager.save()
                logger.info(f"[CookieMiddleware] Saved {name} cookies")
