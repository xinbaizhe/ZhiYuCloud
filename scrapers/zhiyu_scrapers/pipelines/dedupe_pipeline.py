# -*- coding: utf-8 -*-
"""
去重Pipeline
基于Redis实现数据去重
"""

import hashlib
import logging
import redis
from datetime import timedelta
from typing import Optional

from itemadapter import ItemAdapter
from scrapy.utils.project import get_project_settings

logger = logging.getLogger(__name__)


class DedupePipeline:
    """
    去重管道
    使用Redis Set存储已处理的ID，实现去重
    """

    def __init__(self, redis_url: str, dedupe_prefix: str = "zhiyu:dedupe:", ttl_days: int = 7):
        self.redis_url = redis_url
        self.dedupe_prefix = dedupe_prefix
        self.ttl_days = ttl_days
        self.server: Optional[redis.Redis] = None
        self._seen_ids = set()

    @classmethod
    def from_crawler(cls, crawler):
        """
        从Crawler创建Pipeline
        """
        settings = crawler.settings
        redis_url = settings.get("REDIS_URL", "redis://localhost:6379/0")
        dedupe_prefix = settings.get("DEDUPE_PREFIX", "zhiyu:dedupe:")
        ttl_days = settings.getint("DEDUPE_TTL_DAYS", 7)

        return cls(redis_url=redis_url, dedupe_prefix=dedupe_prefix, ttl_days=ttl_days)

    def open_spider(self, spider):
        """
        爬虫启动时连接Redis
        """
        logger.info(f"去重管道启动, redis: {self.redis_url}")

        try:
            # 连接Redis
            if isinstance(self.redis_url, str):
                self.server = redis.from_url(self.redis_url)
            else:
                self.server = self.redis_url

            # 测试连接
            self.server.ping()
            logger.info("Redis连接成功")

        except Exception as e:
            logger.error(f"Redis连接失败: {e}")
            self.server = None

    def process_item(self, item, spider):
        """
        检查并处理去重
        """
        adapter = ItemAdapter(item)

        # 获取唯一ID
        unique_id = adapter.get("id")
        if not unique_id:
            # 如果没有ID，生成一个
            url = adapter.get("url", "")
            title = adapter.get("title", "")
            unique_id = self._generate_id(url, title)
            adapter["id"] = unique_id

        # 检查是否已存在
        if self._is_duplicate(unique_id):
            logger.debug(f"数据重复，跳过: {unique_id}")
            # 返回None表示丢弃
            return None

        # 标记为已处理
        self._mark_processed(unique_id)

        return item

    def _is_duplicate(self, unique_id: str) -> bool:
        """
        检查ID是否已存在
        """
        if not self.server:
            # 如果没有Redis连接，使用内存去重
            if unique_id in self._seen_ids:
                return True
            return False

        try:
            # 使用Redis Set去重
            dedupe_key = f"{self.dedupe_prefix}ids"
            return self.server.sismember(dedupe_key, unique_id)
        except Exception as e:
            logger.warning(f"Redis去重检查失败: {e}")
            return unique_id in self._seen_ids

    def _mark_processed(self, unique_id: str):
        """
        标记为已处理
        """
        if not self.server:
            self._seen_ids.add(unique_id)
            return

        try:
            dedupe_key = f"{self.dedupe_prefix}ids"

            # 添加到Set
            self.server.sadd(dedupe_key, unique_id)

            # 设置过期时间
            self.server.expire(dedupe_key, timedelta(days=self.ttl_days))

        except Exception as e:
            logger.warning(f"Redis标记失败: {e}")
            self._seen_ids.add(unique_id)

    def _generate_id(self, url: str, title: str = "") -> str:
        """
        生成唯一ID
        """
        unique_str = f"{url}:{title}"
        return hashlib.sha256(unique_str.encode()).hexdigest()[:32]

    def close_spider(self, spider):
        """
        爬虫关闭
        """
        logger.info("去重管道关闭")
        if self.server:
            self.server.close()
