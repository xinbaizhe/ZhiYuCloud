package com.zhiyu.llm.provider.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 风险评估结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskResult {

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

    /**
     * 风险描述
     */
    private String description;
}
