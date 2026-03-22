package com.zhiyu.llm.provider.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhiyu.llm.provider.LLMProvider;
import com.zhiyu.llm.provider.PromptTemplates;
import com.zhiyu.llm.provider.dto.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 文心一言Provider
 * 集成百度文心一言大模型API
 */
@Slf4j
@Component
public class WenxinProvider implements LLMProvider {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${llm.providers.wenxin.api-key:}")
    private String apiKey;

    @Value("${llm.providers.wenxin.secret-key:}")
    private String secretKey;

    @Value("${llm.providers.wenxin.model:ernie-4.0-8k}")
    private String model;

    @Value("${llm.providers.wenxin.temperature:0.3}")
    private Double temperature;

    @Value("${llm.providers.wenxin.top-p:0.8}")
    private Double topP;

    @Value("${llm.providers.wenxin.max-tokens:2048}")
    private Integer maxTokens;

    @Value("${llm.providers.wenxin.enabled:false}")
    private Boolean enabled;

    private String accessToken;
    private long tokenExpireTime;

    // 简单缓存
    private final Map<String, String> responseCache = new ConcurrentHashMap<>();

    public WenxinProvider(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public String getName() {
        return "wenxin";
    }

    @Override
    public boolean isEnabled() {
        return enabled && apiKey != null && !apiKey.isEmpty();
    }

    @Override
    public ChatResponse chat(ChatRequest request) {
        try {
            String prompt = request.getPrompt();
            String cacheKey = "wenxin:chat:" + prompt.hashCode();

            // 检查缓存
            if (responseCache.containsKey(cacheKey)) {
                return ChatResponse.builder()
                        .content(responseCache.get(cacheKey))
                        .model(model)
                        .build();
            }

            // 获取AccessToken
            String token = getAccessToken();

            // 构建请求
            Map<String, Object> body = new HashMap<>();
            body.put("messages", Arrays.asList(
                    Map.of("role", "user", "content", prompt)
            ));
            body.put("temperature", request.getTemperature() != null ? request.getTemperature() : temperature);
            body.put("top_p", request.getTopP() != null ? request.getTopP() : topP);

            // 调用API
            String url = "https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat/" + model +
                    "?access_token=" + token;

            String response = restTemplate.postForObject(url, body, String.class);

            // 解析响应
            JsonNode jsonNode = objectMapper.readTree(response);
            String content = jsonNode.get("result").asText();

            // 缓存
            responseCache.put(cacheKey, content);

            return ChatResponse.builder()
                    .content(content)
                    .model(model)
                    .usage(jsonNode.path("usage").path("total_tokens").asInt(0))
                    .build();

        } catch (Exception e) {
            log.error("文心一言调用失败", e);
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
            ChatRequest request = ChatRequest.builder()
                    .prompt(prompt)
                    .temperature(0.3) // 情感分析用较低温度
                    .topP(0.8)
                    .build();

            ChatResponse response = chat(request);

            if (response.getCode() != null && response.getCode() != 200) {
                throw new RuntimeException(response.getError());
            }

            return parseSentimentResult(response.getContent());

        } catch (Exception e) {
            log.error("情感分析失败: {}", text.substring(0, Math.min(50, text.length())), e);
            // 返回默认值
            return SentimentResult.builder()
                    .sentiment("NEUTRAL")
                    .score(0.5)
                    .emotionWords(Collections.emptyList())
                    .confidence(0.0)
                    .summary("分析失败")
                    .build();
        }
    }

    @Override
    public TopicResult extractTopics(String text) {
        try {
            String prompt = PromptTemplates.format(PromptTemplates.TOPIC_EXTRACTION, text);
            ChatRequest request = ChatRequest.builder()
                    .prompt(prompt)
                    .temperature(0.3)
                    .topP(0.8)
                    .build();

            ChatResponse response = chat(request);

            if (response.getCode() != null && response.getCode() != 200) {
                throw new RuntimeException(response.getError());
            }

            return parseTopicResult(response.getContent());

        } catch (Exception e) {
            log.error("主题提取失败", e);
            return TopicResult.builder()
                    .topics(Collections.emptyList())
                    .entities(Collections.emptyList())
                    .keywords(Collections.emptyList())
                    .propagationPath("")
                    .build();
        }
    }

    @Override
    public RiskResult assessRisk(String text) {
        try {
            String prompt = PromptTemplates.format(PromptTemplates.RISK_ASSESSMENT, text);
            ChatRequest request = ChatRequest.builder()
                    .prompt(prompt)
                    .temperature(0.2) // 风险评估用更低温度
                    .topP(0.7)
                    .build();

            ChatResponse response = chat(request);

            if (response.getCode() != null && response.getCode() != 200) {
                throw new RuntimeException(response.getError());
            }

            return parseRiskResult(response.getContent());

        } catch (Exception e) {
            log.error("风险评估失败", e);
            return RiskResult.builder()
                    .level("MEDIUM")
                    .riskPoints(Arrays.asList("评估服务异常"))
                    .suggestions(Arrays.asList("稍后重试"))
                    .description("风险评估失败")
                    .build();
        }
    }

    @Override
    public String generateReport(String data) {
        // 报告生成需要调用专门的报告生成接口
        return chat(ChatRequest.builder().prompt(data).build()).getContent();
    }

    /**
     * 获取Access Token (简化版，实际应使用AK/SK换取)
     */
    private String getAccessToken() {
        // 检查是否过期
        if (accessToken != null && System.currentTimeMillis() < tokenExpireTime) {
            return accessToken;
        }

        try {
            String url = "https://aip.baidubce.com/oauth/2.0/token" +
                    "?grant_type=client_credentials" +
                    "&client_id=" + apiKey +
                    "&client_secret=" + secretKey;

            String response = restTemplate.getForObject(url, String.class);
            JsonNode jsonNode = objectMapper.readTree(response);

            accessToken = jsonNode.get("access_token").asText();
            int expiresIn = jsonNode.get("expires_in").asInt(2592000);
            tokenExpireTime = System.currentTimeMillis() + (expiresIn - 300) * 1000L;

            return accessToken;

        } catch (Exception e) {
            log.error("获取Access Token失败", e);
            throw new RuntimeException("获取Access Token失败: " + e.getMessage(), e);
        }
    }

    /**
     * 解析情感分析结果
     */
    private SentimentResult parseSentimentResult(String jsonContent) {
        try {
            // 清理JSON可能有的markdown代码块标记
            jsonContent = jsonContent.replaceAll("```json", "").replaceAll("```", "").trim();
            JsonNode node = objectMapper.readTree(jsonContent);

            List<String> emotionWords = new ArrayList<>();
            JsonNode wordsNode = node.get("emotionWords");
            if (wordsNode != null && wordsNode.isArray()) {
                wordsNode.forEach(w -> emotionWords.add(w.asText()));
            }

            return SentimentResult.builder()
                    .sentiment(node.get("sentiment").asText("NEUTRAL"))
                    .score(node.get("score").asDouble(0.5))
                    .emotionWords(emotionWords)
                    .confidence(node.get("confidence").asDouble(0.5))
                    .summary(node.has("summary") ? node.get("summary").asText() : "")
                    .build();

        } catch (Exception e) {
            log.warn("解析情感结果失败，使用默认值: {}", e.getMessage());
            return SentimentResult.builder()
                    .sentiment("NEUTRAL")
                    .score(0.5)
                    .emotionWords(Collections.emptyList())
                    .confidence(0.5)
                    .summary(jsonContent)
                    .build();
        }
    }

    private TopicResult parseTopicResult(String jsonContent) {
        try {
            jsonContent = jsonContent.replaceAll("```json", "").replaceAll("```", "").trim();
            JsonNode node = objectMapper.readTree(jsonContent);

            List<String> topics = new ArrayList<>();
            JsonNode tNode = node.get("topics");
            if (tNode != null && tNode.isArray()) {
                tNode.forEach(t -> topics.add(t.asText()));
            }

            List<String> entities = new ArrayList<>();
            JsonNode eNode = node.get("entities");
            if (eNode != null && eNode.isArray()) {
                eNode.forEach(e -> entities.add(e.asText()));
            }

            List<String> keywords = new ArrayList<>();
            JsonNode kNode = node.get("keywords");
            if (kNode != null && kNode.isArray()) {
                kNode.forEach(k -> keywords.add(k.asText()));
            }

            return TopicResult.builder()
                    .topics(topics)
                    .entities(entities)
                    .keywords(keywords)
                    .propagationPath(node.has("propagationPath") ? node.get("propagationPath").asText() : "")
                    .build();

        } catch (Exception e) {
            log.warn("解析主题结果失败: {}", e.getMessage());
            return TopicResult.builder()
                    .topics(Collections.emptyList())
                    .entities(Collections.emptyList())
                    .keywords(Collections.emptyList())
                    .build();
        }
    }

    private RiskResult parseRiskResult(String jsonContent) {
        try {
            jsonContent = jsonContent.replaceAll("```json", "").replaceAll("```", "").trim();
            JsonNode node = objectMapper.readTree(jsonContent);

            List<String> riskPoints = new ArrayList<>();
            JsonNode rpNode = node.get("riskPoints");
            if (rpNode != null && rpNode.isArray()) {
                rpNode.forEach(r -> riskPoints.add(r.asText()));
            }

            List<String> suggestions = new ArrayList<>();
            JsonNode sNode = node.get("suggestions");
            if (sNode != null && sNode.isArray()) {
                sNode.forEach(s -> suggestions.add(s.asText()));
            }

            return RiskResult.builder()
                    .level(node.get("level").asText("MEDIUM"))
                    .riskPoints(riskPoints)
                    .suggestions(suggestions)
                    .description(node.has("description") ? node.get("description").asText() : "")
                    .build();

        } catch (Exception e) {
            log.warn("解析风险结果失败: {}", e.getMessage());
            return RiskResult.builder()
                    .level("MEDIUM")
                    .riskPoints(Collections.emptyList())
                    .suggestions(Collections.emptyList())
                    .description(jsonContent)
                    .build();
        }
    }
}
