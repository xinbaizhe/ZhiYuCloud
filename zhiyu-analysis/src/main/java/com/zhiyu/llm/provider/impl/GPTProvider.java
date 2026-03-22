package com.zhiyu.llm.provider.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhiyu.llm.provider.LLMProvider;
import com.zhiyu.llm.provider.PromptTemplates;
import com.zhiyu.llm.provider.dto.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * GPT-4o Provider
 * 集成OpenAI GPT-4o大模型API
 */
@Slf4j
@Component
public class GPTProvider implements LLMProvider {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${llm.providers.gpt.api-key:}")
    private String apiKey;

    @Value("${llm.providers.gpt.model:gpt-4o}")
    private String model;

    @Value("${llm.providers.gpt.base-url:https://api.openai.com/v1}")
    private String baseUrl;

    @Value("${llm.providers.gpt.temperature:0.3}")
    private Double temperature;

    @Value("${llm.providers.gpt.max-tokens:2048}")
    private Integer maxTokens;

    @Value("${llm.providers.gpt.enabled:false}")
    private Boolean enabled;

    private final Map<String, String> responseCache = new HashMap<>();

    public GPTProvider(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public String getName() {
        return "gpt";
    }

    @Override
    public boolean isEnabled() {
        return enabled && apiKey != null && !apiKey.isEmpty();
    }

    @Override
    public ChatResponse chat(ChatRequest request) {
        try {
            String cacheKey = "gpt:chat:" + request.getPrompt().hashCode();
            if (responseCache.containsKey(cacheKey)) {
                return ChatResponse.builder()
                        .content(responseCache.get(cacheKey))
                        .model(model)
                        .build();
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of("role", "user", "content", request.getPrompt()));

            Map<String, Object> body = new HashMap<>();
            body.put("model", model);
            body.put("messages", messages);
            body.put("temperature", request.getTemperature() != null ? request.getTemperature() : temperature);
            body.put("max_tokens", request.getMaxTokens() != null ? request.getMaxTokens() : maxTokens);

            String url = baseUrl + "/chat/completions";
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            if (response.getStatusCode() != HttpStatus.OK) {
                return ChatResponse.builder()
                        .code(response.getStatusCode().value())
                        .error(response.getBody())
                        .build();
            }

            JsonNode jsonNode = objectMapper.readTree(response.getBody());
            String content = jsonNode.get("choices").get(0).get("message").get("content").asText();

            responseCache.put(cacheKey, content);

            int usage = jsonNode.path("usage").path("total_tokens").asInt(0);

            return ChatResponse.builder()
                    .content(content)
                    .model(model)
                    .usage(usage)
                    .code(200)
                    .build();

        } catch (Exception e) {
            log.error("GPT调用失败", e);
            return ChatResponse.builder()
                    .code(500)
                    .error(e.getMessage())
                    .build();
        }
    }

    @Override
    public SentimentResult analyzeSentiment(String text) {
        try {
            String prompt = PromptTemplates.format(PromptTemplates.SENTIMENT_ANALYSIS, text);
            ChatResponse response = chat(ChatRequest.builder().prompt(prompt).temperature(0.3).build());

            if (response.getCode() != null && response.getCode() != 200) {
                throw new RuntimeException(response.getError());
            }

            return parseSentimentResult(response.getContent());

        } catch (Exception e) {
            log.error("情感分析失败", e);
            return defaultSentimentResult();
        }
    }

    @Override
    public TopicResult extractTopics(String text) {
        try {
            String prompt = PromptTemplates.format(PromptTemplates.TOPIC_EXTRACTION, text);
            ChatResponse response = chat(ChatRequest.builder().prompt(prompt).temperature(0.3).build());

            if (response.getCode() != null && response.getCode() != 200) {
                throw new RuntimeException(response.getError());
            }

            return parseTopicResult(response.getContent());

        } catch (Exception e) {
            log.error("主题提取失败", e);
            return defaultTopicResult();
        }
    }

    @Override
    public RiskResult assessRisk(String text) {
        try {
            String prompt = PromptTemplates.format(PromptTemplates.RISK_ASSESSMENT, text);
            ChatResponse response = chat(ChatRequest.builder().prompt(prompt).temperature(0.2).build());

            if (response.getCode() != null && response.getCode() != 200) {
                throw new RuntimeException(response.getError());
            }

            return parseRiskResult(response.getContent());

        } catch (Exception e) {
            log.error("风险评估失败", e);
            return defaultRiskResult();
        }
    }

    @Override
    public String generateReport(String data) {
        return chat(ChatRequest.builder().prompt(data).temperature(0.5).build()).getContent();
    }

    // ========== Private解析方法 ==========

    private SentimentResult parseSentimentResult(String content) {
        try {
            content = cleanJson(content);
            JsonNode node = objectMapper.readTree(content);

            List<String> words = new ArrayList<>();
            JsonNode wNode = node.get("emotionWords");
            if (wNode != null && wNode.isArray()) {
                wNode.forEach(w -> words.add(w.asText()));
            }

            return SentimentResult.builder()
                    .sentiment(node.get("sentiment").asText("NEUTRAL"))
                    .score(node.get("score").asDouble(0.5))
                    .emotionWords(words)
                    .confidence(node.get("confidence").asDouble(0.5))
                    .summary(node.has("summary") ? node.get("summary").asText() : "")
                    .build();

        } catch (Exception e) {
            log.warn("解析情感结果失败: {}", e.getMessage());
            return defaultSentimentResult();
        }
    }

    private TopicResult parseTopicResult(String content) {
        try {
            content = cleanJson(content);
            JsonNode node = objectMapper.readTree(content);

            return TopicResult.builder()
                    .topics(parseStringArray(node.get("topics")))
                    .entities(parseStringArray(node.get("entities")))
                    .keywords(parseStringArray(node.get("keywords")))
                    .propagationPath(node.has("propagationPath") ? node.get("propagationPath").asText() : "")
                    .build();

        } catch (Exception e) {
            log.warn("解析主题结果失败: {}", e.getMessage());
            return defaultTopicResult();
        }
    }

    private RiskResult parseRiskResult(String content) {
        try {
            content = cleanJson(content);
            JsonNode node = objectMapper.readTree(content);

            return RiskResult.builder()
                    .level(node.get("level").asText("MEDIUM"))
                    .riskPoints(parseStringArray(node.get("riskPoints")))
                    .suggestions(parseStringArray(node.get("suggestions")))
                    .description(node.has("description") ? node.get("description").asText() : "")
                    .build();

        } catch (Exception e) {
            log.warn("解析风险结果失败: {}", e.getMessage());
            return defaultRiskResult();
        }
    }

    private String cleanJson(String content) {
        return content.replaceAll("```json", "").replaceAll("```", "").trim();
    }

    private List<String> parseStringArray(JsonNode node) {
        List<String> list = new ArrayList<>();
        if (node != null && node.isArray()) {
            node.forEach(n -> list.add(n.asText()));
        }
        return list;
    }

    private SentimentResult defaultSentimentResult() {
        return SentimentResult.builder()
                .sentiment("NEUTRAL")
                .score(0.5)
                .emotionWords(Collections.emptyList())
                .confidence(0.0)
                .summary("分析失败")
                .build();
    }

    private TopicResult defaultTopicResult() {
        return TopicResult.builder()
                .topics(Collections.emptyList())
                .entities(Collections.emptyList())
                .keywords(Collections.emptyList())
                .propagationPath("")
                .build();
    }

    private RiskResult defaultRiskResult() {
        return RiskResult.builder()
                .level("MEDIUM")
                .riskPoints(Collections.emptyList())
                .suggestions(Collections.emptyList())
                .description("评估失败")
                .build();
    }
}
