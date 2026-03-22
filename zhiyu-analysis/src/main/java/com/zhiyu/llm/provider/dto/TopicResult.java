package com.zhiyu.llm.provider.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 主题提取结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopicResult {

    /**
     * 核心主题列表
     */
    private List<String> topics;

    /**
     * 实体列表 (人名/地名/机构名等)
     */
    private List<String> entities;

    /**
     * 关键词列表
     */
    private List<String> keywords;

    /**
     * 传播路径描述
     */
    private String propagationPath;
}
