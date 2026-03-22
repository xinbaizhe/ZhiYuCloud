package com.zhiyu.llm.provider.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 情感分析结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SentimentResult {

    /**
     * 情感类别: POSITIVE/NEGATIVE/NEUTRAL
     */
    private String sentiment;

    /**
     * 情感强度 (0-1)
     */
    private Double score;

    /**
     * 关键情感词列表
     */
    private List<String> emotionWords;

    /**
     * 置信度 (0-1)
     */
    private Double confidence;

    /**
     * 分析摘要
     */
    private String summary;
}
