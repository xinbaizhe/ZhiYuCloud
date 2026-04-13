# -*- coding: utf-8 -*-
"""
智舆云 - 微博爬虫
参考 MediaCrawler 优化：固定间隔、Cookie管理、评论采集
"""

import json
import logging
import random
import re
import time
from datetime import datetime
from typing import Dict, Any, List, Optional

import requests
import scrapy
from scrapy.http import Response

from .base_spider import BaseSpider

logger = logging.getLogger(__name__)


class WeiboSpider(BaseSpider):
    """
    微博爬虫
    支持：热搜、评论、用户帖子
    参考 MediaCrawler 实现
    """

    name = "weibo_spider"
    source_type = "WEIBO"

    custom_settings = {
        "ITEM_PIPELINES": {
            'zhiyu_scrapers.pipelines.data_cleaner.DataCleanerPipeline': 100,
            'zhiyu_scrapers.pipelines.dedupe_pipeline.DedupePipeline': 200,
            'zhiyu_scrapers.pipelines.push_pipeline.PushPipeline': 300,
        },
        "DOWNLOAD_DELAY": 2,  # 固定间隔，参考 MediaCrawler
        "CONCURRENT_REQUESTS": 2,
        "COOKIES_ENABLED": False,
        "RETRY_TIMES": 3,
    }

    # 用户代理池
    USER_AGENTS = [
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/119.0.0.0 Safari/537.36",
        "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
    ]

    # 微博 Cookie（需要手动配置，用于获取评论）
    WEIBO_COOKIES = {
        "SUB": "_2A25KL9jFDeRhGeNN6VQS8yrKwzYIHXVouBCbrDV8PUNbmtAGLRHGkV9CS90Ln2fhVLVGBU8pM0z0R2H4IgZ2wT8",
        # 添加更多 Cookie...
    }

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
            "Referer": "https://weibo.com/",
            "X-Requested-With": "XMLHttpRequest",
        })
        # 添加 Cookie
        if self.WEIBO_COOKIES:
            cookie_str = "; ".join([f"{k}={v}" for k, v in self.WEIBO_COOKIES.items()])
            self.session.headers["Cookie"] = cookie_str

    def start_requests(self):
        """
        发送初始请求
        """
        # 1. 微博热搜榜
        hot_url = "https://weibo.com/ajax/side/hotSearch"
        yield scrapy.Request(
            url=hot_url,
            callback=self.parse_hot_search,
            dont_filter=True,
            meta={"type": "hot_search"}
        )

        # 2. 微博热搜 Band（实时）
        band_url = "https://weibo.com/ajax/statuses/hot_band"
        yield scrapy.Request(
            url=band_url,
            callback=self.parse_hot_band,
            dont_filter=True,
            meta={"type": "hot_band"}
        )

    def parse_hot_band(self, response: Response) -> List[Dict]:
        """解析微博热搜 Band"""
        if not self._check_response(response):
            return

        try:
            data = json.loads(response.text)
            band_list = data.get("data", {}).get("band_list", [])

            if not band_list:
                logger.warning("[WeiboSpider] No band_list found")
                return

            for item in band_list:
                parsed = self._parse_hot_item(item)
                if parsed:
                    yield parsed
                    self.stats["success_count"] += 1

                    # 可选：采集评论
                    if parsed.get("mid"):
                        yield from self._crawl_comments(parsed["mid"], parsed["title"])

            logger.info(f"[WeiboSpider] Hot band parsed: {len(band_list)} items")

        except Exception as e:
            logger.error(f"[WeiboSpider] Parse hot band error: {e}")

    def parse_hot_search(self, response: Response) -> List[Dict]:
        """解析微博热搜搜索"""
        if not self._check_response(response):
            return

        try:
            data = json.loads(response.text)
            hotgov = data.get("data", {}).get("hotgov", {})
            bonds = hotgov.get("bonds", [])

            for item in bonds:
                parsed = self._parse_hot_item(item)
                if parsed:
                    yield parsed
                    self.stats["success_count"] += 1

            logger.info(f"[WeiboSpider] Hot search parsed: {len(bonds)} items")

        except Exception as e:
            logger.error(f"[WeiboSpider] Parse hot search error: {e}")

    def _parse_hot_item(self, item: Dict) -> Optional[Dict]:
        """解析热搜条目"""
        try:
            word = item.get("word", item.get("name", ""))
            label = item.get("label", item.get("label_name", ""))
            num = item.get("num", item.get("value", 0))
            is_new = item.get("is_new", item.get("is_new_word", False))
            mid = item.get("mid", item.get("id", ""))

            # 构建内容
            content_parts = [f"话题: {word}"]
            if label:
                content_parts.append(f"标签: {label}")
            if num:
                content_parts.append(f"热度: {num:,}")
            if is_new:
                content_parts.append("新晋热搜")

            unique_id = self.generate_item_id(f"weibo_{word}", word)

            return {
                "id": unique_id,
                "source": self.source_type,
                "spider_name": self.name,
                "source_site": "微博",
                "title": f"【微博热搜】{word}",
                "content": "\n".join(content_parts),
                "summary": word,
                "url": f"https://s.weibo.com/weibo?q={word}",
                "author": "微博热搜",
                "publish_time": self.get_current_time(),
                "keywords": self._extract_keywords(word),
                "hot_value": int(num) if str(num).isdigit() else 0,
                "label": label,
                "is_new": is_new,
                "mid": mid,  # 微博 mid，用于采集评论
                "crawl_time": self.get_current_time(),
                "raw_data": json.dumps(item, ensure_ascii=False)[:2000],
            }

        except Exception as e:
            logger.warning(f"[WeiboSpider] Parse hot item error: {e}")
            return None

    def _crawl_comments(self, mid: str, title: str = "", max_count: int = 20) -> List[Dict]:
        """
        采集微博评论
        注意：评论采集需要登录 Cookie
        """
        if not self.WEIBO_COOKIES.get("SUB"):
            logger.debug(f"[WeiboSpider] No cookies, skipping comments for {mid}")
            return []

        try:
            # 微博评论 API
            comment_url = f"https://m.weibo.cn/api/comments/show?id={mid}&page=1"

            response = self.session.get(comment_url, timeout=10)
            if response.status_code != 200:
                return []

            data = response.json()
            comments = data.get("data", {}).get("hot_data", [])

            for comment in comments[:max_count]:
                parsed = self._parse_comment(comment, mid, title)
                if parsed:
                    yield parsed

            logger.info(f"[WeiboSpider] Comments crawled for {mid}: {len(comments)}")

        except Exception as e:
            logger.warning(f"[WeiboSpider] Crawl comments error: {e}")

    def _parse_comment(self, comment: Dict, mid: str, title: str) -> Optional[Dict]:
        """解析评论"""
        try:
            comment_id = str(comment.get("id", ""))
            text = comment.get("text", comment.get("text_raw", ""))
            user = comment.get("user", {})
            username = user.get("screen_name", "匿名用户")

            like_count = comment.get("like_count", 0)

            unique_id = self.generate_item_id(f"weibo_comment_{comment_id}", text)

            return {
                "id": unique_id,
                "source": self.source_type,
                "spider_name": self.name,
                "source_site": "微博",
                "title": f"评论: {title}",
                "content": text,
                "summary": text[:200] if text else "",
                "url": f"https://weibo.com/comment/{mid}?cid={comment_id}",
                "author": username,
                "publish_time": self.get_current_time(),
                "keywords": [],
                "hot_value": like_count,
                "comment_id": comment_id,
                "mid": mid,
                "like_count": like_count,
                "crawl_time": self.get_current_time(),
                "raw_data": json.dumps(comment, ensure_ascii=False)[:2000],
            }

        except Exception as e:
            logger.warning(f"[WeiboSpider] Parse comment error: {e}")
            return None

    def _check_response(self, response: Response) -> bool:
        """检查响应"""
        if response.status != 200:
            logger.warning(f"[WeiboSpider] Response status: {response.status}")
            return False

        try:
            data = json.loads(response.text)
            if data.get("ok") != 1 and data.get("code") != 0:
                logger.warning(f"[WeiboSpider] API error: {data}")
                return False
            return True
        except json.JSONDecodeError:
            return False

    def _extract_keywords(self, text: str) -> List[str]:
        """提取关键词"""
        keywords = []
        topics = re.findall(r'#([^#]+)#', text)
        keywords.extend(topics)
        users = re.findall(r'@(\w+)', text)
        keywords.extend(users)
        return list(set(keywords))[:10]

    def parse(self, response: Response):
        pass

    def get_current_time(self) -> str:
        return datetime.now().strftime("%Y-%m-%d %H:%M:%S")
