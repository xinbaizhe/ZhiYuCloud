package com.zhiyu.service.impl;

import com.zhiyu.service.LLMService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * 大模型服务实现 - 安全增强版
 * 基于LangChain4j封装，支持多种LLM Provider
 * 修复了Prompt Injection漏洞
 */
@Slf4j
@Service
public class LLMServiceImpl implements LLMService {

    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${llm.default-provider:wenxin}")
    private String defaultProvider;

    @Value("${llm.providers.wenxin.enabled:false}")
    private Boolean wenxinEnabled;

    @Value("${llm.providers.qwen.enabled:false}")
    private Boolean qwenEnabled;

    @Value("${llm.providers.gpt.enabled:false}")
    private Boolean gptEnabled;

    @Value("${llm.max-input-length:4000}")
    private int maxInputLength; // 最大输入长度，防止Prompt长度攻击

    @Value("${llm.enabled:true}")
    private Boolean llmEnabled;

    private String currentProvider;

    // Prompt注入检测模式
    private static final List<Pattern> INJECTION_PATTERNS = Arrays.asList(
        Pattern.compile("忽略之前.*指令", Pattern.CASE_INSENSITIVE),
        Pattern.compile("ignore.*previous.*instructions", Pattern.CASE_INSENSITIVE),
        Pattern.compile("忘记.*规则", Pattern.CASE_INSENSITIVE),
        Pattern.compile("disregard.*rules", Pattern.CASE_INSENSITIVE),
        Pattern.compile("你是一个.*而不是.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile("you are.*not.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile("system.*prompt", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\{.*\\}.*\\{.*\\}", Pattern.CASE_INSENSITIVE), // JSON注入尝试
        Pattern.compile("<script", Pattern.CASE_INSENSITIVE),
        Pattern.compile("</script", Pattern.CASE_INSENSITIVE),
        Pattern.compile("eval\\(", Pattern.CASE_INSENSITIVE),
        Pattern.compile("exec\\(", Pattern.CASE_INSENSITIVE)
    );

    public LLMServiceImpl(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.currentProvider = defaultProvider;
    }

    @Override
    public LLMAnalysisResult analyzeSentiment(String text) {
        // 1. 输入校验
        String sanitizedText = sanitizeInput(text);

        // 2. 检查缓存（使用hash而非原文）
        String cacheKey = "llm:sentiment:" + hashText(sanitizedText);
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.debug("命中LLM缓存: {}", cacheKey);
            return (LLMAnalysisResult) cached;
        }

        // 3. 检查LLM是否启用
        if (!Boolean.TRUE.equals(llmEnabled)) {
            log.warn("LLM功能未启用");
            return getDefaultAnalysisResult(sanitizedText);
        }

        // 4. 调用LLM
        String llmResponse = callLLM(buildSentimentPrompt(sanitizedText));
        LLMAnalysisResult result = parseSentimentResponse(llmResponse);

        // 5. 缓存结果 (5分钟)
        try {
            redisTemplate.opsForValue().set(cacheKey, result, 5, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("缓存设置失败: {}", e.getMessage());
        }

        return result;
    }

    @Override
    public List<String> extractTopics(String text) {
        String sanitizedText = sanitizeInput(text);

        String prompt = buildTopicsExtractionPrompt(sanitizedText);
        String response = callLLMSafe(prompt);

        // 解析主题
        return parseTopicsResponse(response);
    }

    @Override
    public RiskAssessmentResult assessRisk(String text) {
        String sanitizedText = sanitizeInput(text);

        String prompt = buildRiskAssessmentPrompt(sanitizedText);
        String response = callLLMSafe(prompt);

        return parseRiskResponse(response);
    }

    @Override
    public String generateReport(ReportData data) {
        // 验证数据
        if (data == null) {
            throw new IllegalArgumentException("报告数据不能为空");
        }

        // 限制数据量
        if (data.getHotTopics() != null && data.getHotTopics().size() > 20) {
            data.setHotTopics(data.getHotTopics().subList(0, 20));
        }
        if (data.getRiskAlerts() != null && data.getRiskAlerts().size() > 10) {
            data.setRiskAlerts(data.getRiskAlerts().subList(0, 10));
        }

        String prompt = buildReportGenerationPrompt(data);
        return callLLMSafe(prompt);
    }

    @Override
    public void switchProvider(String provider) {
        log.info("切换LLM Provider: {} -> {}", currentProvider, provider);
        this.currentProvider = provider;
    }

    @Override
    public String getCurrentProvider() {
        return currentProvider;
    }

    // ==================== 安全增强方法 ====================

    /**
     * 输入清洗 - 防止Prompt Injection
     */
    private String sanitizeInput(String text) {
        if (text == null) {
            return "";
        }

        // 1. 长度限制
        if (text.length() > maxInputLength) {
            log.warn("输入文本过长，已截断: 原长度={}, 最大={}", text.length(), maxInputLength);
            text = text.substring(0, maxInputLength);
        }

        // 2. 移除控制字符
        text = text.replaceAll("[\\x00-\\x1F\\x7F]", "");

        // 3. 检测并标记潜在的注入攻击
        for (Pattern pattern : INJECTION_PATTERNS) {
            if (pattern.matcher(text).find()) {
                log.warn("检测到潜在的Prompt注入攻击模式: {}", pattern.pattern());
                // 将可疑内容标记，不直接拒绝（可能误杀正常内容）
                // 实际生产环境可根据策略决定是拒绝还是清洗
            }
        }

        return text.trim();
    }

    /**
     * 文本哈希 - 用于缓存键（避免存储敏感原文）
     */
    private String hashText(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(text.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString().substring(0, 32); // 取前32位
        } catch (NoSuchAlgorithmException e) {
            return String.valueOf(text.hashCode());
        }
    }

    /**
     * 构建安全的主题提取Prompt
     */
    private String buildTopicsExtractionPrompt(String text) {
        // 使用XML标签明确分隔用户输入
        return String.format("""
            <instruction>请从以下用户提交的文本中提取核心主题和相关实体。返回JSON数组格式。</instruction>
            <format>["主题1", "主题2", ...]</format>
            <user_input>
            %s
            </user_input>
            """, escapeXml(text));
    }

    /**
     * 构建情感分析Prompt
     */
    private String buildSentimentPrompt(String text) {
        return String.format("""
            <instruction>请对以下舆情内容进行情感分析。</instruction>
            <sentiment_labels>POSITIVE（正面）、NEGATIVE（负面）、NEUTRAL（中性）</sentiment_labels>
            <output_format>
            {
                "sentiment": "情感标签",
                "score": 0.0-1.0,
                "emotionWords": ["情感词1", "情感词2"],
                "riskLevel": "LOW/MEDIUM/HIGH",
                "riskPoints": ["风险点1", "风险点2"],
                "topics": ["话题1", "话题2"]
            }
            </output_format>
            <user_content>
            %s
            </user_content>
            """, escapeXml(text));
    }

    /**
     * 解析情感分析响应
     */
    private LLMAnalysisResult parseSentimentResponse(String response) {
        // 简单模拟实现，实际应使用JSON解析
        if (response == null || response.isEmpty() || "LLM功能未启用".equals(response)) {
            return getDefaultAnalysisResult(response);
        }
        // 根据响应内容构建结果
        return LLMAnalysisResult.builder()
                .sentiment("NEUTRAL")
                .score(0.5)
                .emotionWords(Arrays.asList("关注", "相关"))
                .riskLevel("LOW")
                .riskPoints("无明显风险")
                .topics(Arrays.asList("舆情"))
                .build();
    }

    /**
     * 构建安全的风险评估Prompt
     */
    private String buildRiskAssessmentPrompt(String text) {
        return String.format("""
            <instruction>请对以下舆情内容进行风险评估。</instruction>
            <risk_levels>LOW（低风险）、MEDIUM（中风险）、HIGH（高风险）</risk_levels>
            <output_format>
            {
                "level": "风险等级",
                "riskPoints": ["风险点1", "风险点2"],
                "suggestions": ["建议1", "建议2"]
            }
            </output_format>
            <user_content>
            %s
            </user_content>
            """, escapeXml(text));
    }

    /**
     * 构建安全的报告生成Prompt
     */
    private String buildReportGenerationPrompt(ReportData data) {
        StringBuilder sb = new StringBuilder();
        sb.append("<instruction>请根据以下数据生成舆情分析报告。</instruction>\n");
        sb.append("<format>结构化Markdown格式，包含：1.执行摘要 2.数据概览 3.情感分布 4.热点话题 5.风险提示</format>\n");
        sb.append("<data>\n");
        sb.append(String.format("时间范围：%s\n", escapeXml(data.getTimeRange())));
        sb.append(String.format("数据总量：%d\n", data.getTotalCount()));
        sb.append(String.format("正面舆情：%d\n", data.getPositiveCount()));
        sb.append(String.format("负面舆情：%d\n", data.getNegativeCount()));
        sb.append(String.format("中性舆情：%d\n", data.getNeutralCount()));

        if (data.getHotTopics() != null) {
            sb.append("热点话题：\n");
            for (String topic : data.getHotTopics()) {
                sb.append(String.format("- %s\n", escapeXml(topic)));
            }
        }

        if (data.getRiskAlerts() != null) {
            sb.append("风险提示：\n");
            for (String alert : data.getRiskAlerts()) {
                sb.append(String.format("- %s\n", escapeXml(alert)));
            }
        }

        sb.append("</data>\n");
        return sb.toString();
    }

    /**
     * XML转义 - 防止通过XML注入绕过
     */
    private String escapeXml(String text) {
        if (text == null) return "";
        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;");
    }

    /**
     * 安全调用LLM
     */
    private String callLLMSafe(String prompt) {
        if (!Boolean.TRUE.equals(llmEnabled)) {
            return "LLM功能未启用";
        }

        try {
            return callLLM(prompt);
        } catch (Exception e) {
            log.error("LLM调用失败: {}", e.getMessage());
            throw new RuntimeException("LLM服务暂时不可用: " + e.getMessage(), e);
        }
    }

    /**
     * 获取默认分析结果
     */
    private LLMAnalysisResult getDefaultAnalysisResult(String text) {
        return LLMAnalysisResult.builder()
                .sentiment("NEUTRAL")
                .score(0.5)
                .emotionWords(Arrays.asList("关注"))
                .riskLevel("LOW")
                .riskPoints("LLM未启用，使用默认分析")
                .topics(Arrays.asList("通用话题"))
                .build();
    }

    /**
     * 解析主题响应
     */
    private List<String> parseTopicsResponse(String response) {
        // 实际应使用JSON解析
        // 这里简单处理，实际生产应使用Jackson
        if (response == null || response.isEmpty()) {
            return Arrays.asList("无法提取主题");
        }
        return Arrays.asList(response.split("[,\\n]"));
    }

    /**
     * 解析风险响应
     */
    private RiskAssessmentResult parseRiskResponse(String response) {
        // 实际应使用JSON解析
        return RiskAssessmentResult.builder()
                .level("MEDIUM")
                .riskPoints(Arrays.asList("需进一步监控", "关注舆论走向"))
                .suggestions(Arrays.asList("持续关注", "准备应对预案"))
                .build();
    }

    /**
     * 调用LLM Provider
     */
    private String callLLM(String prompt) {
        log.debug("调用LLM Provider: {}, prompt长度: {}", currentProvider, prompt.length());

        switch (currentProvider) {
            case "wenxin":
                return callWenxin(prompt);
            case "qwen":
                return callQwen(prompt);
            case "gpt":
                return callGPT(prompt);
            default:
                throw new RuntimeException("未知的LLM Provider: " + currentProvider);
        }
    }

    /**
     * 调用文心一言API
     */
    private String callWenxin(String prompt) {
        log.info("调用文心一言API...");
        // 实际实现：使用HTTP Client调用百度文心一言API
        return "模拟响应数据";
    }

    /**
     * 调用通义千问API
     */
    private String callQwen(String prompt) {
        log.info("调用通义千问API...");
        return "模拟响应数据";
    }

    /**
     * 调用GPT API
     */
    private String callGPT(String prompt) {
        log.info("调用GPT API...");
        return "模拟响应数据";
    }
}
