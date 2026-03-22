package com.zhiyu.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

import java.util.List;

/**
 * 大模型服务接口
 */
public interface LLMService {

    /**
     * 情感分析
     * @param text 文本内容
     * @return 分析结果
     */
    LLMAnalysisResult analyzeSentiment(String text);

    /**
     * 主题提取
     * @param text 文本内容
     * @return 主题列表
     */
    List<String> extractTopics(String text);

    /**
     * 风险评估
     * @param text 文本内容
     * @return 风险评估结果
     */
    RiskAssessmentResult assessRisk(String text);

    /**
     * 生成报告
     * @param data 报告数据
     * @return 报告内容
     */
    String generateReport(ReportData data);

    /**
     * 切换模型提供商
     * @param provider 提供商名称
     */
    void switchProvider(String provider);

    /**
     * 获取当前提供商
     * @return 提供商名称
     */
    String getCurrentProvider();

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    class LLMAnalysisResult {
        /**
         * 情感: POSITIVE/NEGATIVE/NEUTRAL
         */
        private String sentiment;
        /**
         * 情感强度 (0-1)
         */
        private Double score;
        /**
         * 关键情感词
         */
        private List<String> emotionWords;
        /**
         * 风险等级: LOW/MEDIUM/HIGH
         */
        private String riskLevel;
        /**
         * 风险点描述
         */
        private String riskPoints;
        /**
         * 主题标签
         */
        private List<String> topics;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    class RiskAssessmentResult {
        /**
         * 风险等级: LOW/MEDIUM/HIGH
         */
        private String level;
        /**
         * 风险点列表
         */
        private List<String> riskPoints;
        /**
         * 应对建议
         */
        private List<String> suggestions;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    class ReportData {
        private String title;
        private Integer totalCount;
        private Integer positiveCount;
        private Integer negativeCount;
        private Integer neutralCount;
        private List<String> hotTopics;
        private List<String> riskAlerts;
        private String timeRange;
    }
}
