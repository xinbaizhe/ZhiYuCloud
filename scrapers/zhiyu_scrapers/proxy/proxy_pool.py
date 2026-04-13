# -*- coding: utf-8 -*-
"""
智舆云 - 代理池模块
参考 MediaCrawler ProxyIpPool 实现
"""

import asyncio
import random
import time
import logging
from typing import Dict, List, Optional
from dataclasses import dataclass
from urllib.parse import urlparse

logger = logging.getLogger(__name__)


@dataclass
class ProxyInfo:
    """代理信息"""
    ip: str
    port: int
    user: Optional[str] = None
    password: Optional[str] = None
    protocol: str = "http"
    expire_time: Optional[float] = None  # 过期时间戳

    def is_expired(self, buffer_seconds: int = 30) -> bool:
        """检查代理是否过期"""
        if self.expire_time is None:
            return False
        return time.time() > (self.expire_time - buffer_seconds)

    def to_url(self) -> str:
        """转换为代理URL"""
        if self.user and self.password:
            return f"http://{self.user}:{self.password}@{self.ip}:{self.port}"
        return f"http://{self.ip}:{self.port}"


class ProxyPool:
    """
    简单代理池实现
    支持代理获取、验证、轮换
    """

    def __init__(self, pool_size: int = 10, validate_on_get: bool = True):
        self.pool_size = pool_size
        self.validate_on_get = validate_on_get
        self.proxies: List[ProxyInfo] = []
        self.current_proxy: Optional[ProxyInfo] = None
        self.validate_url = "https://httpbin.org/ip"

    async def load_proxies(self, provider_name: str = "free") -> None:
        """
        加载代理
        provider_name: free/kuaidaili/wandou
        """
        logger.info(f"[ProxyPool] Loading proxies from provider: {provider_name}")

        if provider_name == "free":
            # 免费代理（仅用于测试，生产环境请使用付费代理）
            self.proxies = await self._fetch_free_proxies()
        elif provider_name == "kuaidaili":
            self.proxies = await self._fetch_kuaidaili_proxies()
        else:
            # 无代理模式
            logger.info("[ProxyPool] No proxy provider configured, running without proxy")
            self.proxies = []

        logger.info(f"[ProxyPool] Loaded {len(self.proxies)} proxies")

    async def _fetch_free_proxies(self) -> List[ProxyInfo]:
        """获取免费代理（仅测试用）"""
        # 这里可以接入免费的代理API
        # 推荐：快代理、豌豆代理等付费服务
        return []

    async def _fetch_kuaidaili_proxies(self) -> List[ProxyInfo]:
        """获取快代理"""
        # 需要配置快代理 API
        return []

    async def _validate_proxy(self, proxy: ProxyInfo) -> bool:
        """验证代理是否可用"""
        try:
            import httpx
            proxy_url = proxy.to_url()

            async with httpx.AsyncClient(proxy=proxy_url, timeout=10) as client:
                response = await client.get(self.validate_url)
                if response.status_code == 200:
                    logger.debug(f"[ProxyPool] Proxy {proxy.ip} is valid")
                    return True
        except Exception as e:
            logger.debug(f"[ProxyPool] Proxy {proxy.ip} validation failed: {e}")
        return False

    async def get_proxy(self) -> Optional[ProxyInfo]:
        """
        获取一个代理
        """
        if not self.proxies:
            # 无代理可用
            logger.warning("[ProxyPool] No proxies available")
            return None

        # 随机选择一个代理
        proxy = random.choice(self.proxies)
        self.proxies.remove(proxy)

        # 验证代理
        if self.validate_on_get:
            if not await self._validate_proxy(proxy):
                logger.warning(f"[ProxyPool] Proxy {proxy.ip} is invalid, trying next")
                return await self.get_proxy()  # 递归尝试下一个

        self.current_proxy = proxy
        logger.info(f"[ProxyPool] Using proxy: {proxy.ip}:{proxy.port}")
        return proxy

    async def get_or_refresh_proxy(self, buffer_seconds: int = 60) -> Optional[ProxyInfo]:
        """
        获取当前代理，过期则刷新
        """
        if self.current_proxy and not self.current_proxy.is_expired(buffer_seconds):
            return self.current_proxy

        logger.info("[ProxyPool] Current proxy expired or not set, refreshing...")
        return await self.get_proxy()

    def return_proxy(self, proxy: ProxyInfo) -> None:
        """
        归还代理到池中
        """
        if proxy and proxy.ip:
            self.proxies.append(proxy)

    def remove_proxy(self, proxy: ProxyInfo) -> None:
        """
        从池中移除代理（当代理失效时）
        """
        if proxy in self.proxies:
            self.proxies.remove(proxy)


class ProxyMiddleware:
    """
    Scrapy 代理中间件
    自动为请求添加代理
    """

    def __init__(self, pool_size: int = 10):
        self.pool = ProxyPool(pool_size=pool_size)
        self.enabled = False

    async def init(self):
        """初始化代理池"""
        await self.pool.load_proxies()
        self.enabled = True

    def process_request(self, request, spider):
        """为请求添加代理"""
        if not self.enabled:
            return None

        # 同步方法，使用事件循环
        loop = asyncio.get_event_loop()
        proxy = loop.run_until_complete(self.pool.get_or_refresh_proxy())

        if proxy:
            request.meta['proxy'] = proxy.to_url()
            logger.debug(f"[ProxyMiddleware] Using proxy for {request.url}: {proxy.ip}")

        return None
