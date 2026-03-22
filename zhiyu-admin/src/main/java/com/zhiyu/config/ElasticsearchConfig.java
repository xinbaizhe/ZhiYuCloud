package com.zhiyu.config;

import org.springframework.context.annotation.Configuration;

/**
 * Elasticsearch配置 - 暂时禁用
 * SentimentDataMapper使用RestTemplate直接操作ES
 */
@Configuration
public class ElasticsearchConfig {
    // 使用SentimentDataMapper中的RestTemplate操作ES
}
