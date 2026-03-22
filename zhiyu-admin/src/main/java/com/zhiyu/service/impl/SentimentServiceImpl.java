package com.zhiyu.service.impl;

import com.zhiyu.entity.SentimentData;
import com.zhiyu.mapper.SentimentDataMapper;
import com.zhiyu.service.AlertService;
import com.zhiyu.service.LLMService;
import com.zhiyu.service.SentimentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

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

    @Override
    public void saveAndAnalyze(SentimentData sentimentData) {
        sentimentData.setId(UUID.randomUUID().toString());
        sentimentData.setStatus("ANALYZING");
        sentimentData.setCrawlTime(LocalDateTime.now());

        sentimentDataMapper.save(sentimentData);
        log.info("舆情数据保存成功: id={}, title={}", sentimentData.getId(), sentimentData.getTitle());

        analyzeAsync(sentimentData.getId());
    }

    @Override
    @Async("sentimentAnalysisExecutor")
    public void batchSaveAndAnalyze(List<SentimentData> dataList) {
        for (SentimentData data : dataList) {
            try {
                saveAndAnalyze(data);
            } catch (Exception e) {
                log.error("批量保存失败: uniqueId={}", data.getUniqueId(), e);
            }
        }
    }

    @Override
    public SentimentData getById(String id) {
        Optional<SentimentData> optional = sentimentDataMapper.findById(id);
        return optional.orElse(null);
    }

    @Override
    public List<SentimentData> search(String keyword, String source, String startTime, String endTime, int page, int size) {
        log.debug("搜索舆情: keyword={}, source={}, page={}, size={}", keyword, source, page, size);
        return StreamSupport.stream(sentimentDataMapper.findAll().spliterator(), false)
                .filter(s -> keyword == null || keyword.isEmpty() ||
                        (s.getTitle() != null && s.getTitle().contains(keyword)) ||
                        (s.getContent() != null && s.getContent().contains(keyword)))
                .filter(s -> source == null || source.isEmpty() || source.equals(s.getSource()))
                .toList();
    }

    @Override
    public List<SourceCount> countBySource() {
        return StreamSupport.stream(sentimentDataMapper.findAll().spliterator(), false)
                .collect(Collectors.groupingBy(
                        s -> s.getSource() != null ? s.getSource() : "UNKNOWN",
                        Collectors.counting()))
                .entrySet().stream()
                .map(e -> new SourceCount(e.getKey(), e.getValue()))
                .toList();
    }

    @Override
    public SentimentDistribution getSentimentDistribution() {
        List<SentimentData> allData = StreamSupport.stream(sentimentDataMapper.findAll().spliterator(), false)
                .filter(s -> s.getSentiment() != null)
                .toList();
        long positive = allData.stream().filter(s -> "POSITIVE".equals(s.getSentiment())).count();
        long negative = allData.stream().filter(s -> "NEGATIVE".equals(s.getSentiment())).count();
        long neutral = allData.stream().filter(s -> "NEUTRAL".equals(s.getSentiment())).count();
        return new SentimentDistribution(positive, negative, neutral);
    }

    private void analyzeAsync(String sentimentDataId) {
        try {
            Optional<SentimentData> optional = sentimentDataMapper.findById(sentimentDataId);
            if (optional.isEmpty()) {
                log.error("舆情数据不存在: id={}", sentimentDataId);
                return;
            }
            SentimentData data = optional.get();

            String content = data.getCleanContent() != null ? data.getCleanContent() : "";
            LLMService.LLMAnalysisResult result = llmService.analyzeSentiment(content);

            data.setSentiment(result.getSentiment());
            data.setSentimentScore(result.getScore());
            data.setRiskLevel(result.getRiskLevel());
            data.setRiskPoints(result.getRiskPoints());
            data.setTopics(String.join(",", result.getTopics()));
            data.setAnalyzeTime(LocalDateTime.now());
            data.setStatus("COMPLETED");

            sentimentDataMapper.save(data);

            if ("HIGH".equals(result.getRiskLevel())) {
                alertService.sendAlert(data);
            }

            log.info("舆情分析完成: id={}, sentiment={}, risk={}",
                    sentimentDataId, result.getSentiment(), result.getRiskLevel());

        } catch (Exception e) {
            log.error("舆情分析失败: id={}", sentimentDataId, e);
            sentimentDataMapper.findById(sentimentDataId).ifPresent(data -> {
                data.setStatus("FAILED");
                sentimentDataMapper.save(data);
            });
        }
    }
}
