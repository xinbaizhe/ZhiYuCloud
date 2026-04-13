package com.zhiyu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhiyu.entity.SentimentData;
import com.zhiyu.mapper.SentimentDataMapper;
import com.zhiyu.service.AlertService;
import com.zhiyu.service.LLMService;
import com.zhiyu.service.SentimentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 舆情数据服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SentimentServiceImpl implements SentimentService {

    private final SentimentDataMapper sentimentDataMapper;
    private final LLMService llmService;
    private final AlertService alertService;
    private final TransactionTemplate transactionTemplate;

    @Override
    public void saveAndAnalyze(SentimentData sentimentData) {
        if (sentimentData.getId() == null || sentimentData.getId().isEmpty()) {
            sentimentData.setId(UUID.randomUUID().toString());
        }
        sentimentData.setStatus("ANALYZING");
        sentimentData.setCrawlTime(LocalDateTime.now());

        sentimentDataMapper.insert(sentimentData);
        log.info("舆情数据保存成功: id={}, title={}", sentimentData.getId(), sentimentData.getTitle());

        // 异步分析
        analyzeAsync(sentimentData.getId());
    }

    @Override
    @Async("sentimentAnalysisExecutor")
    public void batchSaveAndAnalyze(List<SentimentData> dataList) {
        // 同步逐条处理
        for (SentimentData data : dataList) {
            try {
                if (data.getId() == null || data.getId().isEmpty()) {
                    data.setId(UUID.randomUUID().toString());
                }
                data.setStatus("ANALYZING");
                data.setCrawlTime(LocalDateTime.now());
                sentimentDataMapper.insert(data);
                analyzeAsync(data.getId());
            } catch (Exception e) {
                log.error("批量保存失败: uniqueId={}", data.getUniqueId(), e);
            }
        }
    }

    @Override
    public SentimentData getById(String id) {
        return sentimentDataMapper.selectById(id);
    }

    @Override
    public List<SentimentData> search(String keyword, String source, String startTime, String endTime, int page, int size) {
        log.debug("搜索舆情: keyword={}, source={}, startTime={}, endTime={}, page={}, size={}", keyword, source, startTime, endTime, page, size);

        LambdaQueryWrapper<SentimentData> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(SentimentData::getTitle, keyword)
                    .or()
                    .like(SentimentData::getContent, keyword));
        }

        if (source != null && !source.isEmpty()) {
            wrapper.eq(SentimentData::getSource, source);
        }

        // 时间范围筛选
        if (startTime != null && !startTime.isEmpty()) {
            wrapper.ge(SentimentData::getCrawlTime, LocalDateTime.parse(startTime));
        }
        if (endTime != null && !endTime.isEmpty()) {
            wrapper.le(SentimentData::getCrawlTime, LocalDateTime.parse(endTime));
        }

        wrapper.orderByDesc(SentimentData::getCrawlTime);

        // 使用 MyBatis-Plus 分页
        Page<SentimentData> pager = new Page<>(page, size);
        IPage<SentimentData> result = sentimentDataMapper.selectPage(pager, wrapper);

        return result.getRecords();
    }

    @Override
    public List<SourceCount> countBySource() {
        QueryWrapper<SentimentData> wrapper = new QueryWrapper<>();
        wrapper.select("source", "count(*) as count")
                .groupBy("source");

        List<Map<String, Object>> results = sentimentDataMapper.selectMaps(wrapper);

        return results.stream()
                .map(m -> new SourceCount(
                        (String) m.get("source"),
                        ((Long) m.get("count"))
                ))
                .toList();
    }

    @Override
    public SentimentDistribution getSentimentDistribution() {
        long total = sentimentDataMapper.selectCount(null);

        LambdaQueryWrapper<SentimentData> wrapper = new LambdaQueryWrapper<>();
        long positive = sentimentDataMapper.selectCount(wrapper.eq(SentimentData::getSentiment, "POSITIVE"));
        long negative = sentimentDataMapper.selectCount(wrapper.eq(SentimentData::getSentiment, "NEGATIVE"));
        long neutral = sentimentDataMapper.selectCount(wrapper.eq(SentimentData::getSentiment, "NEUTRAL"));

        return new SentimentDistribution(positive, negative, neutral);
    }

    private void analyzeAsync(String sentimentDataId) {
        try {
            SentimentData data = sentimentDataMapper.selectById(sentimentDataId);
            if (data == null) {
                log.error("舆情数据不存在: id={}", sentimentDataId);
                return;
            }

            String content = data.getCleanContent() != null ? data.getCleanContent() :
                    (data.getContent() != null ? data.getContent() : "");

            LLMService.LLMAnalysisResult result = llmService.analyzeSentiment(content);

            // 使用编程式事务确保数据库操作的原子性
            transactionTemplate.executeWithoutResult(status -> {
                data.setSentiment(result.getSentiment());
                data.setSentimentScore(BigDecimal.valueOf(result.getScore()));
                data.setRiskLevel(result.getRiskLevel());
                data.setRiskPoints(result.getRiskPoints());
                data.setTopics(String.join(",", result.getTopics()));
                data.setAnalyzeTime(LocalDateTime.now());
                data.setStatus("COMPLETED");
                sentimentDataMapper.updateById(data);
            });

            if ("HIGH".equals(result.getRiskLevel())) {
                alertService.sendAlert(data);
            }

            log.info("舆情分析完成: id={}, sentiment={}, risk={}",
                    sentimentDataId, result.getSentiment(), result.getRiskLevel());

        } catch (Exception e) {
            log.error("舆情分析失败: id={}", sentimentDataId, e);
            // 失败更新也需要事务
            try {
                transactionTemplate.executeWithoutResult(status -> {
                    SentimentData data = sentimentDataMapper.selectById(sentimentDataId);
                    if (data != null) {
                        data.setStatus("FAILED");
                        sentimentDataMapper.updateById(data);
                    }
                });
            } catch (Exception ex) {
                log.error("更新失败状态异常: id={}", sentimentDataId, ex);
            }
        }
    }
}
