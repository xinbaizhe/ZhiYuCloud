package com.zhiyu.llm.provider.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 对话请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {

    /**
     * 消息内容
     */
    private String prompt;

    /**
     * 历史消息
     */
    private List<ChatMessage> messages;

    /**
     * 模型名称
     */
    private String model;

    /**
     * 温度参数 (0-1)
     */
    private Double temperature;

    /**
     * top_p参数 (0-1)
     */
    private Double topP;

    /**
     * 最大token数
     */
    private Integer maxTokens;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChatMessage {
        private String role; // system, user, assistant
        private String content;
    }
}
