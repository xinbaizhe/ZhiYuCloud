package com.zhiyu.llm.provider;

import com.zhiyu.llm.provider.dto.ChatRequest;
import com.zhiyu.llm.provider.dto.ChatResponse;
import com.zhiyu.llm.provider.dto.SentimentResult;
import com.zhiyu.llm.provider.dto.TopicResult;
import com.zhiyu.llm.provider.dto.RiskResult;

/**
 * LLM Provider接口
 * 定义统一的大模型调用规范
 */
public interface LLMProvider {

    /**
     * 获取Provider名称
     */
    String getName();

    /**
     * 是否启用
     */
    boolean isEnabled();

    /**
     * 通用对话
     */
    ChatResponse chat(ChatRequest request);

    /**
     * 情感分析
     */
    SentimentResult analyzeSentiment(String text);

    /**
     * 主题提取
     */
    TopicResult extractTopics(String text);

    /**
     * 风险评估
     */
    RiskResult assessRisk(String text);

    /**
     * 生成报告
     */
    String generateReport(String data);
}
