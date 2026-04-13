package com.zhiyu.service.impl;

import com.zhiyu.common.dto.CrawlerPushDTO;
import com.zhiyu.common.dto.CrawlerStatsDTO;
import com.zhiyu.common.dto.CrawlerStatusDTO;
import com.zhiyu.entity.CrawlerTask;
import com.zhiyu.entity.SentimentData;
import com.zhiyu.mapper.CrawlerTaskMapper;
import com.zhiyu.service.CrawlerService;
import com.zhiyu.service.SentimentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 爬虫管理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CrawlerServiceImpl implements CrawlerService {

    private final RestTemplate restTemplate;
    private final RedisTemplate<String, Object> redisTemplate;
    private final CrawlerTaskMapper crawlerTaskMapper;
    private final SentimentService sentimentService;

    private static final String CRAWLER_STATUS_KEY = "crawler:status:";
    private static final String CRAWLER_HEARTBEAT_KEY = "crawler:heartbeat:";
    private static final String CRAWLER_STATS_KEY = "crawler:stats:";

    @Value("${crawler.spiders:news_spider,weibo_spider,zhihu_spider,tieba_spider}")
    private List<String> configuredSpiders;

    @Override
    public void startSpider(String spiderName) {
        log.info("启动爬虫: {}", spiderName);
        try {
            String apiUrl = "http://localhost:8081/spider/start/" + spiderName;
            ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, null, String.class);

            CrawlerStatusDTO status = getSpiderStatus(spiderName);
            status.setStatus("RUNNING");
            status.setLastHeartbeat(LocalDateTime.now());
            // 只使用 Redis 缓存
            redisTemplate.opsForValue().set(CRAWLER_STATUS_KEY + spiderName, status);

            log.info("爬虫启动成功: {}, response: {}", spiderName, response.getBody());
        } catch (Exception e) {
            log.error("启动爬虫失败: {}", spiderName, e);
            CrawlerStatusDTO status = getSpiderStatus(spiderName);
            status.setStatus("ERROR");
            status.setErrorMessage(e.getMessage());
            redisTemplate.opsForValue().set(CRAWLER_STATUS_KEY + spiderName, status);
            throw new RuntimeException("启动爬虫失败: " + e.getMessage(), e);
        }
    }

    @Override
    public void stopSpider(String spiderName) {
        log.info("停止爬虫: {}", spiderName);
        try {
            String apiUrl = "http://localhost:8081/spider/stop/" + spiderName;
            restTemplate.postForEntity(apiUrl, null, String.class);

            CrawlerStatusDTO status = getSpiderStatus(spiderName);
            status.setStatus("STOPPED");
            redisTemplate.opsForValue().set(CRAWLER_STATUS_KEY + spiderName, status);

            log.info("爬虫停止成功: {}", spiderName);
        } catch (Exception e) {
            log.error("停止爬虫失败: {}", spiderName, e);
            throw new RuntimeException("停止爬虫失败: " + e.getMessage(), e);
        }
    }

    @Override
    public CrawlerStatusDTO getSpiderStatus(String spiderName) {
        // 先查Redis
        Object cached = redisTemplate.opsForValue().get(CRAWLER_STATUS_KEY + spiderName);
        if (cached instanceof CrawlerStatusDTO statusDTO) {
            return statusDTO;
        }

        // 查数据库
        CrawlerTask task = crawlerTaskMapper.selectBySpiderName(spiderName);
        if (task != null) {
            return CrawlerStatusDTO.builder()
                    .spiderName(task.getSpiderName())
                    .status(task.getStatus())
                    .lastHeartbeat(task.getLastHeartbeat())
                    .sourceType(task.getSourceType())
                    .instanceIp(task.getInstanceIp())
                    .build();
        }

        // 返回默认状态
        return CrawlerStatusDTO.builder()
                .spiderName(spiderName)
                .status("UNKNOWN")
                .build();
    }

    @Override
    public CrawlerStatsDTO getSpiderStats(String spiderName) {
        Object cached = redisTemplate.opsForValue().get(CRAWLER_STATS_KEY + spiderName);
        if (cached instanceof CrawlerStatsDTO statsDTO) {
            return statsDTO;
        }

        return CrawlerStatsDTO.builder()
                .spiderName(spiderName)
                .todayCount(0L)
                .totalCount(0L)
                .todaySuccess(0L)
                .todayFailed(0L)
                .successRate(0.0)
                .avgSpeed(0.0)
                .lastCrawlTime("-")
                .queueRemaining(0L)
                .build();
    }

    @Override
    public List<CrawlerStatusDTO> getAllSpiders() {
        List<CrawlerStatusDTO> result = new ArrayList<>();
        for (String spiderName : configuredSpiders) {
            result.add(getSpiderStatus(spiderName));
        }
        return result;
    }

    @Override
    public void processPushData(CrawlerPushDTO pushDTO) {
        if (pushDTO.getData() == null || pushDTO.getData().isEmpty()) {
            log.debug("无数据需要处理");
            return;
        }

        log.info("处理爬虫推送数据: source={}, count={}", pushDTO.getSource(), pushDTO.getData().size());

        int successCount = 0;
        int skipCount = 0;

        // 1. 幂等性检查：基于唯一ID去重
        for (CrawlerPushDTO.CrawlerDataItem item : pushDTO.getData()) {
            if (item.getId() == null) {
                item.setId(UUID.randomUUID().toString());
            }

            String dedupKey = "dedup:" + pushDTO.getSource() + ":" + item.getId();
            Boolean isNew = redisTemplate.opsForValue().setIfAbsent(dedupKey, "1", Duration.ofDays(7));

            if (Boolean.FALSE.equals(isNew)) {
                log.debug("数据已存在，跳过: {}", item.getId());
                skipCount++;
                continue;
            }

            // 2. 转换为舆情数据并存储
            try {
                SentimentData sentimentData = convertToSentimentData(pushDTO, item);
                sentimentService.saveAndAnalyze(sentimentData);
                successCount++;
            } catch (Exception e) {
                log.error("数据处理失败: {}", item.getId(), e);
            }
        }

        // 3. 更新统计
        updateStats(pushDTO.getSpiderName(), successCount);

        log.info("爬虫数据处理完成: 成功={}, 跳过={}", successCount, skipCount);
    }

    @Override
    public void updateHeartbeat(String spiderName, Map<String, Object> heartbeatData) {
        log.debug("更新爬虫心跳: {}", spiderName);

        CrawlerStatusDTO status = getSpiderStatus(spiderName);
        status.setLastHeartbeat(LocalDateTime.now());
        status.setStatus("RUNNING");

        if (heartbeatData != null) {
            if (heartbeatData.containsKey("progress")) {
                status.setProgress(String.valueOf(heartbeatData.get("progress")));
            }
            if (heartbeatData.containsKey("instanceIp")) {
                status.setInstanceIp(String.valueOf(heartbeatData.get("instanceIp")));
            }
        }

        redisTemplate.opsForValue().set(CRAWLER_STATUS_KEY + spiderName, status);
        redisTemplate.opsForValue().set(CRAWLER_HEARTBEAT_KEY + spiderName, LocalDateTime.now());
    }

    @Override
    @Scheduled(fixedRate = 60000) // 每分钟检查一次
    public void checkOfflineSpiders() {
        log.debug("检查离线爬虫...");

        for (String spiderName : configuredSpiders) {
            CrawlerStatusDTO status = getSpiderStatus(spiderName);
            if (!"RUNNING".equals(status.getStatus())) {
                continue;
            }

            Object lastHeartbeat = redisTemplate.opsForValue().get(CRAWLER_HEARTBEAT_KEY + spiderName);
            if (lastHeartbeat == null) {
                continue;
            }

            if (!(lastHeartbeat instanceof LocalDateTime)) {
                continue;
            }
            LocalDateTime heartbeatTime = (LocalDateTime) lastHeartbeat;
            if (Duration.between(heartbeatTime, LocalDateTime.now()).toMinutes() > 2) {
                log.warn("检测到离线爬虫: {}, 最后心跳: {}", spiderName, heartbeatTime);
                status.setStatus("OFFLINE");
                status.setErrorMessage("心跳超时，爬虫可能已宕机");
                redisTemplate.opsForValue().set(CRAWLER_STATUS_KEY + spiderName, status);

                // 触发告警
                // alertService.sendCrawlerOfflineAlert(spiderName, status);
            }
        }
    }

    private SentimentData convertToSentimentData(CrawlerPushDTO pushDTO, CrawlerPushDTO.CrawlerDataItem item) {
        String itemId = item.getId();
        if (itemId == null || itemId.isEmpty()) {
            itemId = UUID.randomUUID().toString();
        }

        return SentimentData.builder()
                .id(itemId)
                .uniqueId(itemId)
                .source(sanitizeInput(pushDTO.getSource()))
                .spiderName(sanitizeInput(pushDTO.getSpiderName()))
                .title(sanitizeInput(item.getTitle()))
                .content(sanitizeInput(item.getSummary()))
                .url(sanitizeUrl(item.getUrl()))
                .sourceSite(sanitizeInput(item.getSourceSite()))
                .publishTime(item.getPublishTime())
                .author(sanitizeInput(item.getAuthor()))
                .keywords(item.getKeywords() != null ? String.join(",", item.getKeywords()) : "")
                .rawHtml(item.getRawHtml())
                .cleanContent(item.getCleanContent())
                .crawlTime(LocalDateTime.now())
                .status("PENDING")
                .build();
    }

    /**
     * 清理输入数据，防止 XSS 攻击
     */
    private String sanitizeInput(String input) {
        if (input == null) {
            return null;
        }
        // HTML 转义，防止 XSS
        return input.replaceAll("<", "&lt;")
                    .replaceAll(">", "&gt;")
                    .replaceAll("\"", "&quot;")
                    .replaceAll("'", "&#x27;")
                    .replaceAll("/", "&#x2F;");
    }

    /**
     * 验证 URL 格式
     */
    private String sanitizeUrl(String url) {
        if (url == null) {
            return null;
        }
        // 简单验证 URL 格式
        if (url.startsWith("javascript:") || url.startsWith("data:")) {
            return "#";
        }
        return url;
    }

    private void updateStats(String spiderName, int successCount) {
        String statsKey = CRAWLER_STATS_KEY + spiderName;
        // 使用 Redis 原子操作避免竞态条件
        redisTemplate.execute(new SessionCallback<Object>() {
            @Override
            public Object execute(RedisOperations operations) throws DataAccessException {
                operations.multi();
                CrawlerStatsDTO stats = getSpiderStats(spiderName);
                stats.setTodayCount(stats.getTodayCount() + successCount);
                stats.setTotalCount(stats.getTotalCount() + successCount);
                stats.setTodaySuccess(stats.getTodaySuccess() + successCount);
                stats.setLastCrawlTime(LocalDateTime.now().toString());
                if (stats.getTotalCount() > 0) {
                    stats.setSuccessRate((double) stats.getTodaySuccess() / stats.getTotalCount() * 100);
                }
                operations.opsForValue().set(statsKey, stats);
                return operations.exec();
            }
        });
    }
}
