# -*- coding: utf-8 -*-
"""
数据推送Pipeline
将清洗后的数据推送到Java后端
"""

import json
import logging
import time
import uuid
from datetime import datetime
from typing import List, Dict, Any, Optional

import requests
from itemadapter import ItemAdapter
from scrapy.utils.project import get_project_settings

logger = logging.getLogger(__name__)


class PushPipeline:
    """
    数据推送管道
    将数据推送到Java后端API
    """

    # 批量推送的阈值
    BATCH_SIZE = 10
    # 推送间隔(秒)
    PUSH_INTERVAL = 5

    def __init__(
        self,
        push_url: str,
        api_key: str = "",
        timeout: int = 30,
        retry_times: int = 3,
        retry_delay: int = 2
    ):
        self.push_url = push_url
        self.api_key = api_key
        self.timeout = timeout
        self.retry_times = retry_times
        self.retry_delay = retry_delay

        # 数据缓冲
        self._buffer: List[Dict[str, Any]] = []
        self._last_push_time = time.time()
        self._batch_id = str(uuid.uuid4())

        # HTTP会话
        self._session = requests.Session()

    @classmethod
    def from_crawler(cls, crawler):
        """
        从Crawler创建Pipeline
        """
        settings = crawler.settings

        # 获取推送配置
        base_url = settings.get("JAVA_API_BASE_URL", "http://localhost:8080")
        push_endpoint = settings.get("CRAWLER_PUSH_ENDPOINT", "/api/crawler/push")
        push_url = f"{base_url}{push_endpoint}"

        api_key = settings.get("CRAWLER_API_KEY", "")
        timeout = settings.getint("PUSH_TIMEOUT", 30)
        retry_times = settings.getint("PUSH_RETRY_TIMES", 3)

        return cls(
            push_url=push_url,
            api_key=api_key,
            timeout=timeout,
            retry_times=retry_times
        )

    def open_spider(self, spider):
        """
        爬虫启动时的初始化
        """
        logger.info(f"数据推送管道启动, url: {self.push_url}")

        # 初始化Session
        self._session.headers.update({
            "Content-Type": "application/json",
            "User-Agent": "ZhiyuCloud-Spider/1.0"
        })

        if self.api_key:
            self._session.headers["X-API-Key"] = self.api_key

    def process_item(self, item, spider):
        """
        处理数据项
        """
        # Skip None items
        if item is None:
            return item

        adapter = ItemAdapter(item)

        # 转换为字典
        data_item = self._convert_to_push_format(adapter)

        # Skip if conversion failed
        if data_item is None:
            return item

        # 加入缓冲区
        self._buffer.append(data_item)

        # 检查是否需要推送
        if self._should_push():
            self._do_push(spider)

        return item

    def _convert_to_push_format(self, adapter: ItemAdapter) -> Dict[str, Any]:
        """
        转换为推送格式
        """
        try:
            # 处理关键词
            keywords = adapter.get("keywords", [])
            if isinstance(keywords, str):
                keywords = [k.strip() for k in keywords.split(",")]

            # 构建数据项
            return {
                "id": adapter.get("id", ""),
                "title": adapter.get("title", ""),
                "summary": adapter.get("summary", ""),
                "url": adapter.get("url", ""),
                "sourceSite": adapter.get("source_site", ""),
                "publishTime": adapter.get("publish_time", ""),
                "author": adapter.get("author", ""),
                "keywords": keywords,
                "rawHtml": adapter.get("raw_html", ""),
                "cleanContent": adapter.get("clean_content", adapter.get("content", "")),
            }
        except Exception as e:
            logger.error(f"Convert to push format failed: item={dict(adapter)}, error={e}", exc_info=True)
            return None

    def _should_push(self) -> bool:
        """
        判断是否应该推送
        """
        # 达到批量大小
        if len(self._buffer) >= self.BATCH_SIZE:
            return True

        # 达到推送间隔
        if time.time() - self._last_push_time >= self.PUSH_INTERVAL:
            return len(self._buffer) > 0

        return False

    def _do_push(self, spider):
        """
        执行推送
        """
        if not self._buffer:
            return

        # Get source from first buffer item or use default
        source = "NEWS"
        if self._buffer:
            first_item = self._buffer[0]
            if isinstance(first_item, dict):
                source = first_item.get("source", "NEWS")
            elif hasattr(first_item, 'get'):
                source = first_item.get("source", "NEWS")

        # 构建推送数据
        push_data = {
            "source": source,
            "spiderName": spider.name,
            "batchId": self._batch_id,
            "data": self._buffer,
            "pushTime": datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
            "metadata": {
                "count": len(self._buffer),
                "spider_version": "1.0",
            }
        }

        # 重试推送
        for attempt in range(self.retry_times):
            try:
                response = self._session.post(
                    self.push_url,
                    json=push_data,
                    timeout=self.timeout
                )

                if response.status_code == 200:
                    logger.info(f"推送成功: {len(self._buffer)} 条数据")
                    self._buffer.clear()
                    self._last_push_time = time.time()
                    self._batch_id = str(uuid.uuid4())  # 生成新的批次ID
                    return

                logger.warning(f"推送失败: status={response.status_code}, attempt={attempt + 1}")

            except requests.exceptions.Timeout:
                logger.warning(f"推送超时: attempt={attempt + 1}")
            except requests.exceptions.RequestException as e:
                logger.error(f"推送异常: {e}, attempt={attempt + 1}")

            # 等待后重试
            if attempt < self.retry_times - 1:
                time.sleep(self.retry_delay * (attempt + 1))

        # 所有重试都失败
        logger.error(f"推送最终失败: {len(self._buffer)} 条数据")

    def close_spider(self, spider):
        """
        爬虫关闭时推送剩余数据
        """
        logger.info("数据推送管道关闭")

        # 推送剩余数据
        if self._buffer:
            logger.info(f"推送剩余数据: {len(self._buffer)} 条")
            self._do_push(spider)

        self._session.close()


class HeartbeatClient:
    """
    心跳客户端
    定期向Java后端发送爬虫状态
    """

    def __init__(self, heartbeat_url: str, spider_name: str, interval: int = 30):
        self.heartbeat_url = heartbeat_url
        self.spider_name = spider_name
        self.interval = interval
        self._session = requests.Session()

    def send_heartbeat(self, stats: Dict[str, Any]):
        """
        发送心跳
        """
        try:
            data = {
                "spider_name": self.spider_name,
                "status": "RUNNING",
                "stats": stats,
                "timestamp": datetime.now().isoformat(),
            }

            self._session.post(
                self.heartbeat_url,
                json=data,
                timeout=5
            )

        except Exception as e:
            logger.warning(f"心跳发送失败: {e}")

    def close(self):
        """
        关闭
        """
        self._session.close()
