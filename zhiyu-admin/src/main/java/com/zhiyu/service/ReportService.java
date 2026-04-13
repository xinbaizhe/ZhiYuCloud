package com.zhiyu.service;

import com.zhiyu.entity.Report;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 报告服务接口
 */
public interface ReportService {

    /**
     * 生成报告
     * @param type 报告类型: DAILY/WEEKLY/MONTHLY/TOPIC
     * @param format 格式: PDF/EXCEL/WORD
     * @param keywords 关键词
     * @param sources 数据源
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 报告ID
     */
    Long generateReport(String type, String format, String keywords, String sources,
                       LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 获取报告列表
     * @param page 页码
     * @param size 每页大小
     * @return 报告列表
     */
    List<Report> getReportList(int page, int size);

    /**
     * 获取报告详情
     * @param id 报告ID
     * @return 报告信息
     */
    Report getReportById(Long id);

    /**
     * 下载报告
     * @param id 报告ID
     * @return 报告文件路径
     */
    String downloadReport(Long id);

    /**
     * 删除报告
     * @param id 报告ID
     */
    void deleteReport(Long id);

    /**
     * 获取报告统计
     * @return 统计信息
     */
    Map<String, Object> getReportStats();
}