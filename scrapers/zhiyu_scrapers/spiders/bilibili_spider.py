# -*- coding: utf-8 -*-
"""
智舆云 - B站(哔哩哔哩)爬虫
参考 BettaFish 等优秀开源项目优化
"""

import hashlib
import json
import logging
import random
import time
from datetime import datetime
from typing import Dict, Any, List, Optional

import requests
import scrapy
from scrapy.http import Response

from .base_spider import BaseSpider

logger = logging.getLogger(__name__)


class BilibiliSpider(BaseSpider):
    """
    B站爬虫 - 基于公开API采集热搜和热门视频
    参考: BettaFish 项目优化反爬策略
    """

    name = "bilibili_spider"
    source_type = "BILIBILI"

    # B站API
    API_BASE = "https://api.bilibili.com"
    APP_BASE = "https://app.bilibili.com"

    custom_settings = {
        "ITEM_PIPELINES": {
            'zhiyu_scrapers.pipelines.data_cleaner.DataCleanerPipeline': 100,
            'zhiyu_scrapers.pipelines.dedupe_pipeline.DedupePipeline': 200,
            'zhiyu_scrapers.pipelines.push_pipeline.PushPipeline': 300,
        },
        "DOWNLOAD_DELAY": 1.5,
        "CONCURRENT_REQUESTS": 2,
        "COOKIES_ENABLED": False,
        "RETRY_TIMES": 3,
        "DOWNLOAD_TIMEOUT": 30,
        "USER_AGENT": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
    }

    # 用户代理池
    USER_AGENTS = [
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/119.0.0.0 Safari/537.36",
        "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:121.0) Gecko/20100101 Firefox/121.0",
    ]

    def __init__(self, *args, **kwargs):
        super().__init__(*args, **kwargs)
        self.session = requests.Session()
        self._update_headers()

    def _update_headers(self):
        """更新请求头 - 模拟真实浏览器"""
        self.session.headers.update({
            "User-Agent": random.choice(self.USER_AGENTS),
            "Accept": "application/json, text/plain, */*",
            "Accept-Language": "zh-CN,zh;q=0.9,en;q=0.8",
            "Accept-Encoding": "gzip, deflate, br",
            "Referer": "https://www.bilibili.com/",
            "Origin": "https://www.bilibili.com",
            "Connection": "keep-alive",
        })

    def start_requests(self):
        """
        发送初始请求
        """
        # 1. 全站热搜榜
        yield scrapy.Request(
            url=f"{self.API_BASE}/x/web-interface/ranking/v2?rid=0&type=all",
            callback=self.parse_hot_ranking,
            dont_filter=False,
            meta={"type": "hot_ranking", "retry_count": 0}
        )

        # 2. 热门视频
        yield scrapy.Request(
            url=f"{self.API_BASE}/x/web-interface/popular?ps=20&pn=1",
            callback=self.parse_trending,
            dont_filter=False,
            meta={"type": "trending", "retry_count": 0}
        )

        # 3. 热搜列表
        yield scrapy.Request(
            url=f"{self.API_BASE}/x/web-interface/search/hot",
            callback=self.parse_hot_search,
            dont_filter=False,
            meta={"type": "hot_search", "retry_count": 0}
        )

    def parse_hot_ranking(self, response: Response) -> List[Dict]:
        """解析B站全站热搜榜"""
        if not self._check_response(response):
            yield from self._retry_request(response)
            return

        try:
            data = json.loads(response.text)
            if data.get("code") != 0:
                logger.error(f"B站热搜API错误: {data.get('message')}")
                return

            videos = data.get("data", {}).get("list", [])
            for video in videos:
                item = self._parse_video_item(video, "ranking")
                if item:
                    yield item
                    self.stats["success_count"] += 1

            logger.info(f"B站热搜榜解析完成: {len(videos)} 条")

        except Exception as e:
            logger.error(f"解析B站热搜榜失败: {e}")
            self.stats["failed_count"] += 1

    def parse_trending(self, response: Response) -> List[Dict]:
        """解析B站热门视频"""
        if not self._check_response(response):
            yield from self._retry_request(response)
            return

        try:
            data = json.loads(response.text)
            videos = data.get("data", {}).get("list", [])

            for video in videos:
                item = self._parse_video_item(video, "trending")
                if item:
                    yield item
                    self.stats["success_count"] += 1

            logger.info(f"B站热门视频解析完成: {len(videos)} 条")

        except Exception as e:
            logger.error(f"解析B站热门视频失败: {e}")

    def parse_hot_search(self, response: Response) -> List[Dict]:
        """解析B站搜索热搜"""
        if not self._check_response(response):
            yield from self._retry_request(response)
            return

        try:
            data = json.loads(response.text)
            if data.get("code") != 0:
                return

            hot_list = data.get("data", {}).get("list", [])
            for word in hot_list:
                item = self._parse_hot_word(word)
                if item:
                    yield item
                    self.stats["success_count"] += 1

            logger.info(f"B站热搜词解析完成: {len(hot_list)} 条")

        except Exception as e:
            logger.error(f"解析B站热搜词失败: {e}")

    def _parse_video_item(self, video: Dict, source: str = "video") -> Optional[Dict]:
        """解析视频条目"""
        try:
            bvid = video.get("bvid", "")
            if not bvid:
                return None

            # 基本信息
            title = self._clean_html(video.get("title", ""))
            author = video.get("author", video.get("owner", {}).get("name", "未知"))
            description = self._clean_html(video.get("desc", ""))

            # 播放数据
            stat = video.get("stat", {})
            view = int(stat.get("view", 0))
            like = int(stat.get("like", 0))
            coin = int(stat.get("coin", 0))
            favorite = int(stat.get("favorite", 0))
            share = int(stat.get("share", 0))
            danmaku = int(stat.get("danmaku", 0))
            reply = int(stat.get("reply", 0))

            # 热度计算
            hot_value = int(view * 1 + like * 5 + coin * 10 + favorite * 8 + share * 15)

            # 标签
            tags = video.get("tags", [])
            keywords = [t.get("tag_name", "") for t in tags[:5] if isinstance(t, dict)] if tags else []

            # 时长格式化
            duration = video.get("duration", 0)
            duration_str = self._format_duration(duration)

            unique_id = self.generate_item_id(f"bilibili_{bvid}", title)

            return {
                "id": unique_id,
                "source": self.source_type,
                "spider_name": self.name,
                "source_site": "哔哩哔哩",
                "title": f"【B站】{title}",
                "content": f"{description}\n\n播放: {view:,} | 点赞: {like:,} | 投币: {coin:,} | 收藏: {favorite:,} | 弹幕: {danmaku:,}",
                "summary": description[:500] if description else title,
                "url": f"https://www.bilibili.com/video/{bvid}",
                "author": str(author),
                "publish_time": self._parse_timestamp(video.get("pubdate", 0)),
                "keywords": keywords,
                "hot_value": hot_value,
                "view_count": view,
                "like_count": like,
                "coin_count": coin,
                "favorite_count": favorite,
                "share_count": share,
                "danmaku_count": danmaku,
                "reply_count": reply,
                "duration": duration_str,
                "cover_url": video.get("pic", ""),
                "bvid": bvid,
                "aid": video.get("aid", 0),
                "crawl_time": self.get_current_time(),
                "raw_data": json.dumps(video, ensure_ascii=False)[:5000],
            }

        except Exception as e:
            logger.warning(f"解析视频条目失败: {e}")
            return None

    def _parse_hot_word(self, word: Dict) -> Optional[Dict]:
        """解析热搜词"""
        try:
            word_name = word.get("word", "")
            word_type = word.get("word_type", "")
            hot_value = word.get("hot_value", 0)
            label = word.get("label", "")

            unique_id = self.generate_item_id(f"bilibili_hot_{word_name}", word_name)

            return {
                "id": unique_id,
                "source": self.source_type,
                "spider_name": self.name,
                "source_site": "哔哩哔哩",
                "title": f"【B站热搜】{word_name}",
                "content": f"热搜话题: {word_name}\n热度值: {hot_value:,}\n标签: {label}",
                "summary": word_name,
                "url": f"https://search.bilibili.com/all?keyword={word_name}",
                "author": "B站热搜",
                "publish_time": self.get_current_time(),
                "keywords": self._extract_keywords(word_name),
                "hot_value": int(hot_value),
                "label": label,
                "word_type": word_type,
                "crawl_time": self.get_current_time(),
            }

        except Exception as e:
            logger.warning(f"解析热搜词失败: {e}")
            return None

    def _check_response(self, response: Response) -> bool:
        """检查响应是否有效"""
        if response.status != 200:
            logger.warning(f"响应状态码异常: {response.status}")
            return False

        try:
            data = json.loads(response.text)
            if data.get("code") != 0:
                logger.warning(f"API返回错误: {data.get('message')}")
                return False
            return True
        except json.JSONDecodeError:
            logger.warning("JSON解析失败")
            return False

    def _retry_request(self, response):
        """重试失败的请求"""
        retry_count = response.meta.get("retry_count", 0)
        if retry_count < 3:
            retry_count += 1
            logger.info(f"重试请求 ({retry_count}/3): {response.url}")
            yield scrapy.Request(
                url=response.url,
                callback=response.callback,
                dont_filter=True,
                meta={"type": response.meta.get("type"), "retry_count": retry_count}
            )

    def _clean_html(self, text: str) -> str:
        """清理HTML标签"""
        if not text:
            return ""
        import re
        text = re.sub(r'<[^>]+>', '', text)
        text = text.replace("&nbsp;", " ").replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">")
        return text.strip()

    def _format_duration(self, duration: int) -> str:
        """格式化时长"""
        if not duration:
            return "00:00"
        minutes = duration // 60
        seconds = duration % 60
        return f"{minutes:02d}:{seconds:02d}"

    def _parse_timestamp(self, timestamp: int) -> str:
        """解析时间戳"""
        if not timestamp:
            return self.get_current_time()
        try:
            dt = datetime.fromtimestamp(timestamp)
            return dt.strftime("%Y-%m-%d %H:%M:%S")
        except Exception:
            return self.get_current_time()

    def _extract_keywords(self, text: str) -> List[str]:
        """提取关键词"""
        keywords = []
        import re
        # 提取【标签】
        tags = re.findall(r'【([^】]+)】', text)
        keywords.extend(tags)
        # 提取话题
        topics = re.findall(r'#([^#]+)#', text)
        keywords.extend(topics)
        # 清理后取词
        clean = re.sub(r'\[.*?\]', '', text)
        clean = re.sub(r'#\w+#', '', clean)
        words = [w for w in clean.split() if len(w) > 1]
        keywords.extend(words[:3])
        return list(set(keywords))[:10]

    def parse(self, response: Response):
        pass

    def get_current_time(self) -> str:
        return datetime.now().strftime("%Y-%m-%d %H:%M:%S")
