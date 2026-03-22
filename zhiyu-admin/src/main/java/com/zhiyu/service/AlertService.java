package com.zhiyu.service;

import com.zhiyu.entity.SentimentData;

/**
 * 告警服务接口
 */
public interface AlertService {

    /**
     * 发送舆情告警
     * @param sentimentData 舆情数据
     */
    void sendAlert(SentimentData sentimentData);

    /**
     * 发送爬虫离线告警
     * @param spiderName 爬虫名称
     */
    void sendCrawlerOfflineAlert(String spiderName);

    /**
     * 发送系统告警
     * @param title 告警标题
     * @param content 告警内容
     * @param level 告警级别
     */
    void sendSystemAlert(String title, String content, String level);
}
