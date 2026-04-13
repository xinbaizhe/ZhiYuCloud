# -*- coding: utf-8 -*-
"""
智舆云 - 抖音爬虫
参考优秀开源项目优化反爬策略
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


class DouyinSpider(BaseSpider):
    """
    抖音爬虫 - 采集热搜榜单
    注意: 抖音有较强的反爬机制，需配合代理池使用
    """

    name = "douyin_spider"
    source_type = "DOUYIN"

    custom_settings = {
        "ITEM_PIPELINES": {
            'zhiyu_scrapers.pipelines.data_cleaner.DataCleanerPipeline': 100,
            'zhiyu_scrapers.pipelines.dedupe_pipeline.DedupePipeline': 200,
            'zhiyu_scrapers.pipelines.push_pipeline.PushPipeline': 300,
        },
        "DOWNLOAD_DELAY": 3,
        "CONCURRENT_REQUESTS": 1,
        "COOKIES_ENABLED": False,
        "RETRY_TIMES": 2,
        "DOWNLOAD_TIMEOUT": 45,
    }

    # 用户代理池
    USER_AGENTS = [
        "Mozilla/5.0 (iPhone; CPU iPhone OS 16_6 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/16.6 Mobile/15E148 Safari/604.1",
        "Mozilla/5.0 (iPhone; CPU iPhone OS 17_1 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.1 Mobile/15E148 Safari/604.1",
        "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.6099.144 Mobile Safari/537.36",
        "Mozilla/5.0 (Linux; Android 13; SM-G998B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.6099.144 Mobile Safari/537.36",
    ]

    # 抖音热点API
    HOT_SEARCH_URL = "https://www.douyin.com/aweme/v1/web/hot/search/list/"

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
            "Referer": "https://www.douyin.com/",
            "Cookie": f"ttwid=1; s_v_web_id=verify_{random.randint(10000000, 99999999)};",
        })

    def start_requests(self):
        """发送初始请求"""
        headers = {
            "User-Agent": random.choice(self.USER_AGENTS),
            "Referer": "https://www.douyin.com/",
            "Cookie": "ttwid=1; s_v_web_id=verify_test;",
        }

        # 尝试官方API
        yield scrapy.Request(
            url=self.HOT_SEARCH_URL,
            callback=self.parse_hot_search,
            dont_filter=True,
            meta={"type": "hot_search", "retry_count": 0},
            headers=headers
        )

    def parse_hot_search(self, response: Response) -> List[Dict]:
        """解析抖音热搜"""
        if not self._check_response(response):
            yield from self._retry_request(response)
            return

        try:
            data = json.loads(response.text)
            word_list = data.get("data", {}).get("word_list", [])

            if not word_list:
                logger.warning("热搜列表为空，尝试备用解析")
                yield from self.parse_backup(response)
                return

            for word in word_list:
                item = self._parse_hot_word(word)
                if item:
                    yield item
                    self.stats["success_count"] += 1

            logger.info(f"抖音热搜解析完成: {len(word_list)} 条")

        except json.JSONDecodeError as e:
            logger.error(f"JSON解析失败: {e}")
            yield from self.parse_backup(response)
        except Exception as e:
            logger.error(f"解析抖音热搜失败: {e}")

    def parse_backup(self, response: Response) -> List[Dict]:
        """备用解析 - 从页面HTML提取"""
        try:
            text = response.text
            # 提取热搜词
            patterns = [
                r'"word":"([^"]+)"',
                r'"hot_value":(\d+)',
                r'"sentence_id":"([^"]+)"',
            ]

            words = re.findall(r'"word":"([^"]+)"', text)[:50]
            values = re.findall(r'"hot_value":(\d+)', text)[:50]
            ids = re.findall(r'"sentence_id":"([^"]+)"', text)[:50]

            for i, word in enumerate(words):
                unique_id = self.generate_item_id(f"douyin_{ids[i] if i < len(ids) else i}", word)
                hot_value = int(values[i]) if i < len(values) else 0

                yield {
                    "id": unique_id,
                    "source": self.source_type,
                    "spider_name": self.name,
                    "source_site": "抖音",
                    "title": f"【抖音热搜】{word}",
                    "content": f"热搜话题: {word}\n热度值: {hot_value:,}",
                    "summary": word,
                    "url": f"https://www.douyin.com/search/{word}",
                    "author": "抖音热搜",
                    "publish_time": self.get_current_time(),
                    "keywords": self._extract_keywords(word),
                    "hot_value": hot_value,
                    "crawl_time": self.get_current_time(),
                }
                self.stats["success_count"] += 1

            logger.info(f"抖音热搜(备用)解析完成: {len(words)} 条")

        except Exception as e:
            logger.error(f"备用解析失败: {e}")

    def _parse_hot_word(self, word: Dict) -> Optional[Dict]:
        """解析热搜词"""
        try:
            word_value = word.get("word", "")
            if not word_value:
                return None

            hot_value = word.get("hot_value", 0)
            sentence_id = str(word.get("id", word.get("sentence_id", "")))
            label = word.get("label", "")
            desc = word.get("desc", "")
            video_count = word.get("video_count", 0)

            unique_id = self.generate_item_id(f"douyin_{sentence_id}", word_value)

            return {
                "id": unique_id,
                "source": self.source_type,
                "spider_name": self.name,
                "source_site": "抖音",
                "title": f"【抖音热搜】{word_value}",
                "content": self._build_content(word_value, desc, hot_value, video_count, label),
                "summary": desc[:500] if desc else word_value,
                "url": f"https://www.douyin.com/search/{word_value}",
                "author": "抖音热搜",
                "publish_time": self.get_current_time(),
                "keywords": self._extract_keywords(word_value),
                "hot_value": int(hot_value) if hot_value else 0,
                "video_count": int(video_count) if video_count else 0,
                "label": label,
                "description": desc,
                "crawl_time": self.get_current_time(),
                "raw_data": json.dumps(word, ensure_ascii=False)[:5000],
            }

        except Exception as e:
            logger.warning(f"解析热搜词失败: {e}")
            return None

    def _build_content(self, word: str, desc: str, hot_value: int, video_count: int, label: str) -> str:
        """构建内容"""
        parts = [f"热搜话题: {word}"]
        if desc:
            parts.append(f"话题描述: {desc}")
        parts.append(f"热度值: {hot_value:,}")
        if video_count:
            parts.append(f"相关视频: {video_count:,} 个")
        if label:
            parts.append(f"标签: {label}")
        return "\n".join(parts)

    def _check_response(self, response: Response) -> bool:
        """检查响应"""
        if response.status != 200:
            return False
        try:
            data = json.loads(response.text)
            return data.get("status_code", 0) == 0
        except json.JSONDecodeError:
            return False

    def _retry_request(self, response):
        """重试"""
        retry_count = response.meta.get("retry_count", 0)
        if retry_count < 2:
            retry_count += 1
            logger.info(f"重试 ({retry_count}/2): {response.url}")
            yield scrapy.Request(
                url=response.url,
                callback=response.callback,
                dont_filter=True,
                meta={"type": response.meta.get("type"), "retry_count": retry_count},
                headers={"User-Agent": random.choice(self.USER_AGENTS)}
            )

    def _extract_keywords(self, text: str) -> List[str]:
        """提取关键词"""
        keywords = []
        topics = re.findall(r'#([^#]+)#', text)
        keywords.extend(topics)
        users = re.findall(r'@(\w+)', text)
        keywords.extend(users)
        chinese = re.findall(r'[\u4e00-\u9fa5]{2,}', text)
        keywords.extend(chinese[:3])
        return list(set(keywords))[:10]

    def parse(self, response: Response):
        pass

    def get_current_time(self) -> str:
        return datetime.now().strftime("%Y-%m-%d %H:%M:%S")
