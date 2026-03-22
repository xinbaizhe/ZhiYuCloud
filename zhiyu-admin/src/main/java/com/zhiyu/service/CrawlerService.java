package com.zhiyu.service;

import com.zhiyu.common.dto.CrawlerPushDTO;
import com.zhiyu.common.dto.CrawlerStatsDTO;
import com.zhiyu.common.dto.CrawlerStatusDTO;

import java.util.List;
import java.util.Map;

/**
 * 爬虫管理服务接口
 */
public interface CrawlerService {

    /**
     * 启动爬虫
     * @param spiderName 爬虫名称
     */
    void startSpider(String spiderName);

    /**
     * 停止爬虫
     * @param spiderName 爬虫名称
     */
    void stopSpider(String spiderName);

    /**
     * 获取爬虫状态
     * @param spiderName 爬虫名称
     * @return 爬虫状态
     */
    CrawlerStatusDTO getSpiderStatus(String spiderName);

    /**
     * 获取爬虫统计
     * @param spiderName 爬虫名称
     * @return 爬虫统计
     */
    CrawlerStatsDTO getSpiderStats(String spiderName);

    /**
     * 获取所有爬虫状态列表
     * @return 爬虫状态列表
     */
    List<CrawlerStatusDTO> getAllSpiders();

    /**
     * 处理爬虫推送的数据
     * @param pushDTO 推送数据
     */
    void processPushData(CrawlerPushDTO pushDTO);

    /**
     * 更新爬虫心跳
     * @param spiderName 爬虫名称
     * @param heartbeatData 心跳数据
     */
    void updateHeartbeat(String spiderName, Map<String, Object> heartbeatData);

    /**
     * 检查爬虫是否离线
     */
    void checkOfflineSpiders();
}
