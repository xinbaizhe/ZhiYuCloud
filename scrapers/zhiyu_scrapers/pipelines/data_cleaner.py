# -*- coding: utf-8 -*-
"""
数据清洗Pipeline
处理原始数据：去噪、分词、敏感词过滤、格式标准化
"""

import re
import logging
from typing import List

import chardet
import jieba
from itemadapter import ItemAdapter

logger = logging.getLogger(__name__)


class DataCleanerPipeline:
    """
    数据清洗管道
    """

    # 敏感词列表 (简化示例)
    SENSITIVE_WORDS = [
        "暴力", "恐怖", "色情", "赌博", "毒品",
        "分裂", "颠覆", "邪教", "谣言"
    ]

    # 需要移除的HTML标签
    HTML_TAG_PATTERN = re.compile(r'<[^>]+>')

    # 特殊字符模式
    SPECIAL_CHAR_PATTERN = re.compile(r'[\x00-\x08\x0b-\x0c\x0e-\x1f\x7f-\x9f]')

    def open_spider(self, spider):
        """
        爬虫启动时的初始化
        """
        logger.info("数据清洗管道启动")

        # 初始化jieba分词
        jieba.initialize()

        # 添加自定义词典 (可选)
        # jieba.load_userdict("user_dict.txt")

    def process_item(self, item, spider):
        """
        处理每个数据项
        """
        adapter = ItemAdapter(item)

        # 1. 检测并转换编码
        if adapter.get("raw_html"):
            adapter["raw_html"] = self._detect_and_convert_encoding(adapter["raw_html"])

        # 2. 清洗标题
        if adapter.get("title"):
            adapter["title"] = self._clean_text(adapter["title"])

        # 3. 清洗正文内容
        if adapter.get("content"):
            adapter["content"] = self._clean_text(adapter["content"])

            # 分词处理 (可选，存储分词结果)
            adapter["content_tokens"] = self._tokenize(adapter["content"])

        # 4. 清洗摘要
        if adapter.get("summary"):
            adapter["summary"] = self._clean_text(adapter["summary"])[:500]

        # 5. 敏感词检测
        sensitive_found = self._check_sensitive_words(adapter.get("title", ""), adapter.get("content", ""))
        adapter["sensitive_flag"] = len(sensitive_found) > 0
        adapter["sensitive_words"] = sensitive_found

        # 6. 提取正文 (去掉HTML标签)
        if adapter.get("clean_content"):
            adapter["clean_content"] = self._remove_html_tags(adapter["clean_content"])

        # 7. 标准化URL
        if adapter.get("url"):
            adapter["url"] = self._normalize_url(adapter["url"])

        return item

    def _detect_and_convert_encoding(self, raw_html: str) -> str:
        """
        检测并转换编码
        """
        try:
            # 如果已经是str，直接返回
            if isinstance(raw_html, str):
                return raw_html

            # 检测编码
            result = chardet.detect(raw_html)
            encoding = result.get("encoding", "utf-8")
            confidence = result.get("confidence", 0)

            if confidence > 0.7:
                return raw_html.decode(encoding, errors="ignore")

            # 默认使用utf-8
            return raw_html.decode("utf-8", errors="ignore")

        except Exception as e:
            logger.warning(f"编码转换失败: {e}")
            return raw_html

    def _clean_text(self, text: str) -> str:
        """
        清洗文本
        """
        if not text:
            return ""

        # 移除特殊字符
        text = self.SPECIAL_CHAR_PATTERN.sub("", text)

        # 移除多余空白
        text = re.sub(r'\s+', ' ', text)

        # 移除首尾空白
        text = text.strip()

        return text

    def _remove_html_tags(self, html: str) -> str:
        """
        移除HTML标签
        """
        if not html:
            return ""

        # 移除HTML标签
        text = self.HTML_TAG_PATTERN.sub("", html)

        # 解码HTML实体
        html_entities = {
            "&nbsp;": " ",
            "&amp;": "&",
            "&lt;": "<",
            "&gt;": ">",
            "&quot;": '"',
            "&#39;": "'",
        }
        for entity, char in html_entities.items():
            text = text.replace(entity, char)

        return text

    def _tokenize(self, text: str) -> List[str]:
        """
        分词处理
        """
        if not text:
            return []

        # 使用jieba分词
        tokens = jieba.lcut(text)

        # 过滤停用词和短词
        stop_words = {"的", "了", "在", "是", "我", "有", "和", "就", "不", "人", "都", "一", "一个", "上", "也", "很", "到", "说", "要", "去", "你", "会", "着", "没有", "看", "好", "自己", "这"}
        tokens = [t for t in tokens if len(t) > 1 and t not in stop_words]

        return tokens

    def _check_sensitive_words(self, title: str, content: str) -> List[str]:
        """
        检查敏感词
        """
        text = (title + content).lower()
        found = []

        for word in self.SENSITIVE_WORDS:
            if word.lower() in text:
                found.append(word)

        return found

    def _normalize_url(self, url: str) -> str:
        """
        标准化URL
        """
        if not url:
            return ""

        # 移除URL中的锚点
        url = url.split("#")[0]

        # 移除多余的斜杠
        url = re.sub(r'([^:]/)/+', r'\1', url)

        return url.strip()

    def close_spider(self, spider):
        """
        爬虫关闭时的清理
        """
        logger.info("数据清洗管道关闭")
