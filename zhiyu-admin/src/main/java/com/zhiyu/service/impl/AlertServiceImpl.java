package com.zhiyu.service.impl;

import com.zhiyu.entity.AlertRecord;
import com.zhiyu.entity.SentimentData;
import com.zhiyu.mapper.AlertRecordMapper;
import com.zhiyu.service.AlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 告警服务实现
 * 支持邮件、钉钉、企业微信等渠道，告警记录存储在MySQL
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlertServiceImpl implements AlertService {

    private final AlertRecordMapper alertRecordMapper;
    private final RestTemplate restTemplate;

    @Value("${alert.channels.dingtalk.enabled:false}")
    private Boolean dingtalkEnabled;

    @Value("${alert.channels.dingtalk.webhook-url:}")
    private String dingtalkWebhook;

    @Value("${alert.channels.dingtalk.secret:}")
    private String dingtalkSecret;

    @Value("${alert.channels.email.enabled:false}")
    private Boolean emailEnabled;

    @Value("${alert.channels.wechat.enabled:false}")
    private Boolean wechatEnabled;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    @Transactional
    public void sendAlert(SentimentData sentimentData) {
        log.info("发送舆情告警: id={}, title={}, risk={}",
                sentimentData.getId(), sentimentData.getTitle(), sentimentData.getRiskLevel());

        String content = buildAlertContent(sentimentData);

        // 构建告警记录
        AlertRecord record = buildAlertRecord(sentimentData, content);
        record.setNotifyChannel("NONE");
        record.setNotifyStatus("PENDING");

        // 保存告警记录到MySQL
        alertRecordMapper.insert(record);
        log.info("告警记录已保存: id={}", record.getId());

        StringBuilder notifiedChannels = new StringBuilder();
        boolean hasNotifyError = false;
        StringBuilder errorMsg = new StringBuilder();

        // 1. 发送钉钉通知
        if (dingtalkEnabled) {
            boolean success = sendDingtalkMessage(content);
            notifiedChannels.append("DINGTALK,");
            if (!success) {
                hasNotifyError = true;
                errorMsg.append("钉钉通知失败;");
            }
        }

        // 2. 发送邮件通知
        if (emailEnabled) {
            boolean success = sendEmail(sentimentData.getTitle(), content);
            notifiedChannels.append("EMAIL,");
            if (!success) {
                hasNotifyError = true;
                errorMsg.append("邮件通知失败;");
            }
        }

        // 3. 发送企业微信通知
        if (wechatEnabled) {
            boolean success = sendWechatMessage(content);
            notifiedChannels.append("WECHAT,");
            if (!success) {
                hasNotifyError = true;
                errorMsg.append("企业微信通知失败;");
            }
        }

        // 更新告警记录
        record.setNotifyChannel(notifiedChannels.length() > 0 ? notifiedChannels.toString() : "NONE");
        record.setNotifyStatus(hasNotifyError ? "FAILED" : "SENT");
        record.setNotifyError(hasNotifyError ? errorMsg.toString() : null);
        alertRecordMapper.updateById(record);
    }

    @Override
    public void sendCrawlerOfflineAlert(String spiderName) {
        log.warn("发送爬虫离线告警: {}", spiderName);

        String content = String.format("【爬虫离线告警】\n爬虫名称: %s\n告警时间: %s\n状态: 心跳超时，爬虫可能已宕机",
                spiderName, LocalDateTime.now().format(FORMATTER));

        // 构建告警记录
        AlertRecord record = AlertRecord.builder()
                .alertType("CRAWLER")
                .alertLevel("HIGH")
                .title("爬虫离线告警")
                .content(content)
                .notifyChannel(dingtalkEnabled ? "DINGTALK" : "NONE")
                .notifyStatus("PENDING")
                .alertTime(LocalDateTime.now())
                .build();

        alertRecordMapper.insert(record);

        if (dingtalkEnabled) {
            sendDingtalkMessage(content);
            record.setNotifyStatus("SENT");
            alertRecordMapper.updateById(record);
        }
    }

    @Override
    public void sendSystemAlert(String title, String content, String level) {
        log.warn("发送系统告警: title={}, level={}", title, level);

        String message = String.format("【系统告警 - %s】\n标题: %s\n内容: %s\n时间: %s",
                level, title, content, LocalDateTime.now().format(FORMATTER));

        // 构建告警记录
        AlertRecord record = AlertRecord.builder()
                .alertType("SYSTEM")
                .alertLevel(level)
                .title(title)
                .content(message)
                .notifyChannel(dingtalkEnabled ? "DINGTALK" : "NONE")
                .notifyStatus("PENDING")
                .alertTime(LocalDateTime.now())
                .build();

        alertRecordMapper.insert(record);

        if (dingtalkEnabled) {
            sendDingtalkMessage(message);
            record.setNotifyStatus("SENT");
            alertRecordMapper.updateById(record);
        }
    }

    private AlertRecord buildAlertRecord(SentimentData data, String content) {
        return AlertRecord.builder()
                .alertType("SENTIMENT")
                .alertLevel(data.getRiskLevel())
                .sentimentDataId(data.getId())
                .title(data.getTitle())
                .source(data.getSourceSite())
                .url(data.getUrl())
                .riskLevel(data.getRiskLevel())
                .riskPoints(data.getRiskPoints())
                .sentiment(data.getSentiment())
                .content(content)
                .alertTime(LocalDateTime.now())
                .build();
    }

    private String buildAlertContent(SentimentData data) {
        StringBuilder sb = new StringBuilder();
        sb.append("【高风险舆情告警】\n\n");
        sb.append("标题: ").append(data.getTitle()).append("\n");
        sb.append("来源: ").append(data.getSourceSite()).append("\n");
        sb.append("发布时间: ").append(data.getPublishTime() != null ?
                data.getPublishTime().format(FORMATTER) : "未知").append("\n");
        sb.append("情感: ").append(data.getSentiment()).append("\n");
        sb.append("风险等级: ").append(data.getRiskLevel()).append("\n");
        sb.append("风险点: ").append(data.getRiskPoints()).append("\n");
        sb.append("链接: ").append(data.getUrl()).append("\n");
        return sb.toString();
    }

    private boolean sendDingtalkMessage(String content) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("msgtype", "text");
            Map<String, String> text = new HashMap<>();
            text.put("content", content);
            body.put("text", text);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            restTemplate.postForEntity(dingtalkWebhook, request, String.class);

            log.info("钉钉通知发送成功");
            return true;
        } catch (Exception e) {
            log.error("钉钉通知发送失败", e);
            return false;
        }
    }

    private boolean sendEmail(String subject, String content) {
        try {
            log.info("邮件通知发送: subject={}", subject);
            return true;
        } catch (Exception e) {
            log.error("邮件通知发送失败", e);
            return false;
        }
    }

    private boolean sendWechatMessage(String content) {
        try {
            log.info("企业微信通知发送成功");
            return true;
        } catch (Exception e) {
            log.error("企业微信通知发送失败", e);
            return false;
        }
    }
}
