package com.zhiyu.llm.provider;

/**
 * LLM提示词模板
 * 可复用的舆情分析提示词
 */
public class PromptTemplates {

    /**
     * 情感分析提示词
     */
    public static final String SENTIMENT_ANALYSIS = """
            请对以下舆情文本进行情感分析。

            要求：
            1. 判断情感类别：正面（POSITIVE）、负面（NEGATIVE）、中性（NEUTRAL）
            2. 给出情感强度分数（0到1之间的数值，0最负面，1最正面，0.5为中性）
            3. 提取关键情感词（最多5个）
            4. 给出置信度分数（0到1）

            请以JSON格式返回：
            {
                "sentiment": "情感类别",
                "score": 情感强度数值,
                "emotionWords": ["情感词1", "情感词2", ...],
                "confidence": 置信度数值,
                "summary": "一句话总结"
            }

            文本内容：
            %s
            """;

    /**
     * 主题提取提示词
     */
    public static final String TOPIC_EXTRACTION = """
            请从以下舆情文本中提取主题和实体。

            要求：
            1. 提取核心主题（最多5个）
            2. 提取实体（人名、地名、机构名等）
            3. 提取关键词（最多10个）
            4. 描述传播路径（如果有）

            请以JSON格式返回：
            {
                "topics": ["主题1", "主题2", ...],
                "entities": ["实体1", "实体2", ...],
                "keywords": ["关键词1", "关键词2", ...],
                "propagationPath": "传播路径描述"
            }

            文本内容：
            %s
            """;

    /**
     * 风险评估提示词
     */
    public static final String RISK_ASSESSMENT = """
            请对以下舆情内容进行风险评估。

            要求：
            1. 判断风险等级：LOW（低风险）、MEDIUM（中风险）、HIGH（高风险）
            2. 列出主要风险点（最多5个）
            3. 给出应对建议（最多5条）

            请以JSON格式返回：
            {
                "level": "风险等级",
                "riskPoints": ["风险点1", "风险点2", ...],
                "suggestions": ["建议1", "建议2", ...],
                "description": "风险描述"
            }

            文本内容：
            %s
            """;

    /**
     * 报告生成提示词
     */
    public static final String REPORT_GENERATION = """
            请根据以下数据生成舆情分析报告。

            数据概览：
            - 时间范围：%s
            - 数据总量：%d
            - 正面舆情：%d (占比 %.1f%%)
            - 负面舆情：%d (占比 %.1f%%)
            - 中性舆情：%d (占比 %.1f%%)

            热点话题：
            %s

            风险提示：
            %s

            请生成结构化的Markdown格式报告，包含：
            1. 执行摘要（100字以内）
            2. 数据概览（用表格展示）
            3. 情感分布分析
            4. 热点话题解读（列出前5个）
            5. 风险提示与建议
            6. 总结与展望

            报告标题：%s
            """;

    /**
     * 批量情感分析提示词
     */
    public static final String BATCH_SENTIMENT_ANALYSIS = """
            请对以下多条舆情文本进行批量情感分析。

            要求：
            1. 每条文本判断情感类别：POSITIVE/NEGATIVE/NEUTRAL
            2. 每条文本给出情感强度分数（0-1）
            3. 按顺序返回结果

            请以JSON数组格式返回：
            [
                {"index": 0, "sentiment": "类别", "score": 0.5, "summary": "简述"},
                {"index": 1, "sentiment": "类别", "score": 0.5, "summary": "简述"},
                ...
            ]

            文本列表：
            %s
            """;

    /**
     * 生成指定格式内容的提示词
     */
    public static String format(String template, Object... args) {
        return String.format(template, args);
    }
}
