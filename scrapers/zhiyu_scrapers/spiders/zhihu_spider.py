# -*- coding: utf-8 -*-
"""
智舆云 - 知乎爬虫
参考优秀开源项目优化
"""

import hashlib
import json
import logging
import random
import re
from datetime import datetime
from typing import Dict, Any, List, Optional

import requests
import scrapy
from scrapy.http import Response

from .base_spider import BaseSpider

logger = logging.getLogger(__name__)


class ZhihuSpider(BaseSpider):
    """
    知乎爬虫 - 采集热榜问答
    注意: 知乎有反爬机制，需注意频率
    """

    name = "zhihu_spider"
    source_type = "ZHIHU"

    custom_settings = {
        "ITEM_PIPELINES": {
            'zhiyu_scrapers.pipelines.data_cleaner.DataCleanerPipeline': 100,
            'zhiyu_scrapers.pipelines.dedupe_pipeline.DedupePipeline': 200,
            'zhiyu_scrapers.pipelines.push_pipeline.PushPipeline': 300,
        },
        "DOWNLOAD_DELAY": 2,
        "CONCURRENT_REQUESTS": 2,
        "COOKIES_ENABLED": False,
        "RETRY_TIMES": 3,
        "DOWNLOAD_TIMEOUT": 30,
    }

    # 用户代理池
    USER_AGENTS = [
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/119.0.0.0 Safari/537.36",
        "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
    ]

    def __init__(self, *args, **kwargs):
        super().__init__(*args, **kwargs)
        self.session = requests.Session()
        self._update_headers()

    def _update_headers(self):
        """更新请求头"""
        self.session.headers.update({
            "User-Agent": random.choice(self.USER_AGENTS),
            "Accept": "application/json, text/plain, */*",
            "Accept-Language": "zh-CN,zh;q=0.9,en;q=0.8",
            "Accept-Encoding": "gzip, deflate, br",
            "Referer": "https://www.zhihu.com/",
            "x-api-version": "3.0.91",
            "x-app-za": "OS=Web",
            "x-requested-with": "fetch",
        })

    def start_requests(self):
        """发送初始请求"""
        # 知乎热榜
        yield scrapy.Request(
            url="https://api.zhihu.com/wisdom/hot_list",
            callback=self.parse_hot_list,
            dont_filter=True,
            meta={"type": "hot_list", "retry_count": 0}
        )

        # 知乎热搜
        yield scrapy.Request(
            url="https://www.zhihu.com/api/v3/feed/topstory/hot-lists/total?limit=50&desktop=true",
            callback=self.parse_topstory,
            dont_filter=True,
            meta={"type": "topstory", "retry_count": 0}
        )

        # 知乎科学热榜
        yield scrapy.Request(
            url="https://www.zhihu.com/api/v3/feed/topstory/hot-lists/science?limit=20&desktop=true",
            callback=self.parse_science,
            dont_filter=True,
            meta={"type": "science", "retry_count": 0}
        )

    def parse_hot_list(self, response: Response) -> List[Dict]:
        """解析知乎热榜API"""
        if not self._check_response(response):
            yield from self._retry_request(response)
            return

        try:
            data = json.loads(response.text)

            # 处理不同数据格式
            if isinstance(data, dict):
                items = data.get("data", [])
            else:
                items = data if isinstance(data, list) else []

            for item in items:
                parsed = self._parse_hot_item(item)
                if parsed:
                    yield parsed
                    self.stats["success_count"] += 1

            logger.info(f"知乎热榜解析完成: {self.stats['success_count']} 条")

        except Exception as e:
            logger.error(f"解析知乎热榜失败: {e}")
            self.stats["failed_count"] += 1

    def parse_topstory(self, response: Response) -> List[Dict]:
        """解析知乎热榜(新格式)"""
        if not self._check_response(response):
            yield from self._retry_request(response)
            return

        try:
            data = json.loads(response.text)
            items = data.get("data", [])

            for item in items:
                target = item.get("target", {})
                parsed = self._parse_target_item(target)
                if parsed:
                    yield parsed
                    self.stats["success_count"] += 1

            logger.info(f"知乎热榜(topstory)解析完成: {len(items)} 条")

        except Exception as e:
            logger.error(f"解析知乎topstory失败: {e}")

    def parse_science(self, response: Response) -> List[Dict]:
        """解析科学热榜"""
        if not self._check_response(response):
            yield from self._retry_request(response)
            return

        try:
            data = json.loads(response.text)
            items = data.get("data", [])

            for item in items:
                target = item.get("target", {})
                parsed = self._parse_target_item(target)
                if parsed:
                    yield parsed
                    self.stats["success_count"] += 1

            logger.info(f"知乎科学热榜解析完成: {len(items)} 条")

        except Exception as e:
            logger.error(f"解析科学热榜失败: {e}")

    def _parse_hot_item(self, item: Dict) -> Optional[Dict]:
        """解析热榜条目"""
        try:
            question = item.get("question", {})
            title = question.get("title", "")
            if not title:
                return None

            question_id = question.get("id", "")
            excerpt = self._clean_text(item.get("excerpt", ""))
            answer_count = question.get("answer_count", 0)
            follower_count = question.get("follower_count", 0)

            # 热度指标
            metric = item.get("metric", {})
            heat_value = int(metric.get("hot_list_goal_value", 0))

            # 标签
            topics = item.get("topics", [])
            keywords = [t.get("name", "") for t in topics[:5] if isinstance(t, dict)]

            unique_id = self.generate_item_id(f"zhihu_{question_id}", title)

            return {
                "id": unique_id,
                "source": self.source_type,
                "spider_name": self.name,
                "source_site": "知乎",
                "title": f"【知乎热榜】{title}",
                "content": f"{excerpt}\n\n回答数: {answer_count:,} | 关注者: {follower_count:,}",
                "summary": excerpt[:500] if excerpt else title[:500],
                "url": f"https://www.zhihu.com/question/{question_id}",
                "author": item.get("author", {}).get("name", "匿名用户"),
                "publish_time": self.get_current_time(),
                "keywords": keywords,
                "hot_value": heat_value,
                "answer_count": answer_count,
                "follower_count": follower_count,
                "crawl_time": self.get_current_time(),
                "raw_data": json.dumps(item, ensure_ascii=False)[:5000],
            }

        except Exception as e:
            logger.warning(f"解析热榜条目失败: {e}")
            return None

    def _parse_target_item(self, target: Dict) -> Optional[Dict]:
        """解析target格式"""
        try:
            title = target.get("title", "")
            if not title:
                return None

            question_id = target.get("id", "")
            excerpt = self._clean_text(target.get("excerpt", ""))
            answer_count = target.get("answer_count", 0)

            # 热度
            heat_value = int(target.get("heat", 0) or target.get("score", 0))

            unique_id = self.generate_item_id(f"zhihu_target_{question_id}", title)

            # 提取URL
            url = target.get("url", "")
            if "api/v4/" in url:
                url = url.replace("api/v4/", "")

            return {
                "id": unique_id,
                "source": self.source_type,
                "spider_name": self.name,
                "source_site": "知乎",
                "title": f"【知乎热榜】{title}",
                "content": f"{excerpt}\n\n回答数: {answer_count:,}",
                "summary": excerpt[:500] if excerpt else title[:500],
                "url": url or f"https://www.zhihu.com/question/{question_id}",
                "author": target.get("author", {}).get("name", "匿名用户"),
                "publish_time": self.get_current_time(),
                "keywords": self._extract_keywords(title),
                "hot_value": heat_value,
                "answer_count": answer_count,
                "crawl_time": self.get_current_time(),
                "raw_data": json.dumps(target, ensure_ascii=False)[:5000],
            }

        except Exception as e:
            logger.warning(f"解析target条目失败: {e}")
            return None

    def _check_response(self, response: Response) -> bool:
        """检查响应"""
        if response.status != 200:
            return False
        try:
            data = json.loads(response.text)
            # 检查是否被限制
            if isinstance(data, dict) and data.get("error"):
                return False
            return True
        except json.JSONDecodeError:
            return False

    def _retry_request(self, response):
        """重试"""
        retry_count = response.meta.get("retry_count", 0)
        if retry_count < 3:
            retry_count += 1
            logger.info(f"重试 ({retry_count}/3): {response.url}")
            yield scrapy.Request(
                url=response.url,
                callback=response.callback,
                dont_filter=True,
                meta={"type": response.meta.get("type"), "retry_count": retry_count},
                headers={"User-Agent": random.choice(self.USER_AGENTS)}
            )

    def _clean_text(self, text: str) -> str:
        """清理文本"""
        if not text:
            return ""
        text = re.sub(r'<[^>]+>', '', text)
        text = text.replace("&nbsp;", " ").replace("&amp;", "&")
        return text.strip()

    def _extract_keywords(self, title: str) -> List[str]:
        """提取关键词"""
        keywords = []
        topics = re.findall(r'「([^」]+)」', title)
        keywords.extend(topics)
        if "：" in title:
            keywords.append(title.split("：")[0])
        return list(set(keywords))[:10]

    def parse(self, response: Response):
        pass

    def get_current_time(self) -> str:
        return datetime.now().strftime("%Y-%m-%d %H:%M:%S")
