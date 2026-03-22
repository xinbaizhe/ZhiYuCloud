package com.zhiyu.service;

import com.zhiyu.entity.SentimentData;
import java.util.List;

/**
 * 舆情数据服务接口
 */
public interface SentimentService {

    /**
     * 保存并分析舆情数据
     * @param sentimentData 舆情数据
     */
    void saveAndAnalyze(SentimentData sentimentData);

    /**
     * 批量保存并分析
     * @param dataList 舆情数据列表
     */
    void batchSaveAndAnalyze(List<SentimentData> dataList);

    /**
     * 根据ID查询
     * @param id ID
     * @return 舆情数据
     */
    SentimentData getById(String id);

    /**
     * 分页查询
     * @param keyword 关键词
     * @param source 来源
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param page 页码
     * @param size 页大小
     * @return 舆情数据列表
     */
    List<SentimentData> search(String keyword, String source,
                               String startTime, String endTime, int page, int size);

    /**
     * 统计各来源数量
     * @return 来源统计
     */
    List<SourceCount> countBySource();

    /**
     * 统计情感分布
     * @return 情感统计
     */
    SentimentDistribution getSentimentDistribution();

    class SourceCount {
        private String source;
        private Long count;
        public SourceCount(String source, Long count) {
            this.source = source;
            this.count = count;
        }
        public String getSource() { return source; }
        public Long getCount() { return count; }
    }

    class SentimentDistribution {
        private Long positive;
        private Long negative;
        private Long neutral;
        public SentimentDistribution(Long positive, Long negative, Long neutral) {
            this.positive = positive;
            this.negative = negative;
            this.neutral = neutral;
        }
        public Long getPositive() { return positive; }
        public Long getNegative() { return negative; }
        public Long getNeutral() { return neutral; }
    }
}
