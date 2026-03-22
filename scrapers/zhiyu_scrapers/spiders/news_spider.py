# -*- coding: utf-8 -*-
"""
智舆云 - 新闻爬虫
采集新闻网站的舆情数据
"""

import json
import logging
import re
from typing import List, Dict, Any

from bs4 import BeautifulSoup
from scrapy.http import Response

from .base_spider import BaseSpider

logger = logging.getLogger(__name__)


class NewsSpider(BaseSpider):
    """
    新闻爬虫
    支持通用新闻网站的列表页+详情页采集
    """

    name = "news_spider"
    source_type = "NEWS"

    # 爬虫配置
    custom_settings = {
        "ITEM_PIPELINES": {
            "zhiyu_scrapers.pipelines.data_cleaner.DataCleanerPipeline": 100,
            "zhiyu_scrapers.pipelines.dedupe_pipeline.DedupePipeline": 200,
            "zhiyu_scrapers.pipelines.push_pipeline.PushPipeline": 300,
        }
    }

    # 新闻源配置 (示例)
    NEWS_SOURCES = [
        {
            "name": "新浪新闻",
            "start_url": "https://news.sina.com.cn/",
            "list_pattern": "//div[@class='news-article']//h2/a",
            "article_pattern": "//div[@class='article']",
            "title_selector": "//h1[@class='main-title']/text()",
            "content_selector": "//div[@id='artibody']//p/text()",
            "author_selector": "//span[@class='author']/text()",
            "time_selector": "//span[@class='date']/text()",
        },
        {
            "name": "网易新闻",
            "start_url": "https://news.163.com/",
            "list_pattern": "//div[@class='news_title']//a",
            "article_pattern": "//div[@class='article']",
            "title_selector": "//h1[@class='post_title']/text()",
            "content_selector": "//div[@id='endText']//p/text()",
            "author_selector": "//a[@class='ep-editor']/text()",
            "time_selector": "//div[@class='post_time_source']/text()",
        },
    ]

    def __init__(self, *args, **kwargs):
        super().__init__(*args, **kwargs)
        self.current_source = None

    def parse(self, response: Response) -> Dict[str, Any]:
        """
        解析新闻页面
        """
        try:
            # 判断是列表页还是详情页
            if self._is_list_page(response):
                yield from self.parse_list_page(response)
            else:
                yield from self.parse_detail_page(response)

        except Exception as e:
            logger.error(f"解析页面失败: {response.url}, error: {e}")

    def _is_list_page(self, response: Response) -> bool:
        """
        判断是否为列表页
        """
        # 通过URL或内容特征判断
        url = response.url
        if "article" not in url and ("list" in url or "news" in url):
            return True
        # 检查是否存在文章特征
        return not bool(response.css("h1"))

    def parse_list_page(self, response: Response) -> List[Dict[str, Any]]:
        """
        解析列表页，提取详情页URL
        """
        urls = []

        # 使用XPath或CSS选择器提取链接
        links = response.css("a::attr(href)").getall()

        for link in links:
            if link and self._is_valid_article_url(link):
                full_url = response.urljoin(link)
                if full_url not in urls:
                    urls.append(full_url)

        logger.info(f"列表页: {response.url}, 发现 {len(urls)} 个文章链接")

        # 发送请求到详情页
        for url in urls:
            yield scrapy.Request(
                url,
                callback=self.parse_detail_page,
                errback=self.handle_error,
                meta={"spider_name": self.name}
            )

    def parse_detail_page(self, response: Response) -> Dict[str, Any]:
        """
        解析详情页，提取文章信息
        """
        self.stats["success_count"] += 1
        self.stats["last_crawl_time"] = response.url

        # 提取标题
        title = self._extract_title(response)

        # 提取正文
        content = self._extract_content(response)

        # 提取作者
        author = self._extract_author(response)

        # 提取发布时间
        publish_time = self._extract_publish_time(response)

        # 提取来源网站
        source_site = self._extract_source_site(response)

        # 提取关键词
        keywords = self._extract_keywords(response)

        if not title or not content:
            logger.warning(f"内容不完整，跳过: {response.url}")
            return

        # 生成唯一ID
        unique_id = self.generate_item_id(response.url, title)

        # 构建数据项
        item = {
            "id": unique_id,
            "source": self.source_type,
            "spider_name": self.name,
            "source_site": source_site,
            "title": title.strip(),
            "content": content.strip(),
            "summary": content.strip()[:500],  # 前500字符作为摘要
            "url": response.url,
            "author": author,
            "publish_time": publish_time,
            "keywords": keywords,
            "crawl_time": self.get_current_time(),
            "raw_html": response.text[:10000],  # 保存部分原始HTML
        }

        logger.info(f"采集成功: {title[:30]}...")

        # 更新心跳
        self.update_heartbeat()

        yield item

    def _extract_title(self, response: Response) -> str:
        """
        提取标题
        """
        # 尝试多种选择器
        selectors = [
            "h1::text",
            "h1.title::text",
            ".article-title::text",
            ".post_title::text",
            "title::text",
        ]

        for selector in selectors:
            title = response.css(selector).get()
            if title:
                return title.strip()

        return ""

    def _extract_content(self, response: Response) -> str:
        """
        提取正文内容
        """
        content_parts = []

        # 使用多个选择器尝试
        selectors = [
            "div#endText p::text",
            "div.article-content p::text",
            "div#artibody p::text",
            "div.content p::text",
            "article p::text",
        ]

        for selector in selectors:
            parts = response.css(selector).getall()
            if parts:
                content_parts = parts
                break

        # 如果CSS选择器失败，尝试BeautifulSoup
        if not content_parts:
            content = self._extract_with_beautifulsoup(response)
            if content:
                return content

        return "\n".join([p.strip() for p in content_parts if p.strip()])

    def _extract_with_beautifulsoup(self, response: Response) -> str:
        """
        使用BeautifulSoup提取正文
        """
        try:
            soup = BeautifulSoup(response.text, "lxml")

            # 移除脚本和样式
            for script in soup(["script", "style"]):
                script.decompose()

            # 尝试常见的文章容器
            article_tags = soup.find_all("article")
            if article_tags:
                text = " ".join([tag.get_text() for tag in article_tags])
                return text.strip()

            # 尝试div.content
            content_divs = soup.find_all("div", class_=re.compile(r"content|article|post"))
            if content_divs:
                text = " ".join([div.get_text() for div in content_divs])
                return text.strip()

            return ""

        except Exception as e:
            logger.warning(f"BeautifulSoup提取失败: {e}")
            return ""

    def _extract_author(self, response: Response) -> str:
        """
        提取作者
        """
        selectors = [
            "span.author::text",
            "a.author::text",
            "span.name::text",
            ".ep-editor::text",
            "meta[name='author']::attr(content)",
        ]

        for selector in selectors:
            author = response.css(selector).get()
            if author:
                return author.strip()

        return "未知"

    def _extract_publish_time(self, response: Response) -> str:
        """
        提取发布时间
        """
        selectors = [
            "span.time::text",
            "span.date::text",
            "meta[property='article:published_time']::attr(content)",
            ".post_time_source::text",
        ]

        for selector in selectors:
            time_str = response.css(selector).get()
            if time_str:
                return self.parse_date(time_str)

        return self.get_current_time()

    def _extract_source_site(self, response: Response) -> str:
        """
        提取来源网站
        """
        # 从URL提取域名
        from urllib.parse import urlparse
        parsed = urlparse(response.url)
        return parsed.netloc.replace("www.", "")

    def _extract_keywords(self, response: Response) -> List[str]:
        """
        提取关键词
        """
        # 从meta标签提取
        keywords = response.css("meta[name='keywords']::attr(content)").get()
        if keywords:
            return [k.strip() for k in keywords.split(",")]

        # 从tag提取
        tags = response.css(".article-tag::text").getall()
        if tags:
            return [t.strip() for t in tags]

        return []

    def _is_valid_article_url(self, url: str) -> bool:
        """
        判断是否为有效的文章URL
        """
        if not url:
            return False

        # 必须是以http开头的完整URL
        if not url.startswith("http"):
            return False

        # 排除分页和索引页
        exclude_patterns = ["index.html", "list.html", "page=", "#"]
        for pattern in exclude_patterns:
            if pattern in url:
                return False

        # 文章URL通常包含年月
        if re.search(r"/\d{4}/\d{2}/", url) or re.search(r"20\d{2}-\d{2}", url):
            return True

        # 包含article关键字
        if "article" in url or "news" in url:
            return True

        return False

    def get_current_time(self) -> str:
        """
        获取当前时间
        """
        from datetime import datetime
        return datetime.now().strftime("%Y-%m-%d %H:%M:%S")
