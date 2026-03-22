package com.zhiyu.llm.provider.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 对话响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {

    /**
     * 响应内容
     */
    private String content;

    /**
     * 使用的模型
     */
    private String model;

    /**
     * 消耗的token数
     */
    private Integer usage;

    /**
     * 状态码
     */
    private Integer code;

    /**
     * 错误信息
     */
    private String error;
}
