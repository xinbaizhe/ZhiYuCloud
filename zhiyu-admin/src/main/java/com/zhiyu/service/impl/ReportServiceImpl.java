package com.zhiyu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhiyu.entity.Report;
import com.zhiyu.entity.SentimentData;
import com.zhiyu.mapper.ReportMapper;
import com.zhiyu.mapper.SentimentDataMapper;
import com.zhiyu.service.ReportService;
import com.zhiyu.service.SentimentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 报告服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ReportMapper reportMapper;
    private final SentimentDataMapper sentimentDataMapper;
    private final SentimentService sentimentService;

    private static final String REPORT_DIR = "reports/";
    private static final DateTimeFormatter FILE_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    @Override
    @Async
    public Long generateReport(String type, String format, String keywords, String sources,
                               LocalDateTime startDate, LocalDateTime endDate) {
        log.info("开始生成报告: type={}, format={}, keywords={}", type, format, keywords);

        // 1. 创建报告记录
        Report report = Report.builder()
                .title(buildReportTitle(type, startDate, endDate))
                .type(type)
                .format(format)
                .status("GENERATING")
                .keywords(keywords)
                .sources(sources)
                .startDate(startDate)
                .endDate(endDate)
                .creator("system")
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        reportMapper.insert(report);
        Long reportId = report.getId();

        try {
            // 2. 查询数据
            List<SentimentData> dataList = querySentimentData(keywords, sources, startDate, endDate);
            log.info("查询到舆情数据: {} 条", dataList.size());

            // 3. 生成报告文件
            String filePath = generateReportFile(reportId, type, format, dataList, startDate, endDate);

            // 4. 更新报告状态
            File file = new File(filePath);
            report.setFilePath(filePath);
            report.setFileSize(file.exists() ? file.length() : 0);
            report.setStatus("COMPLETED");
            report.setUpdateTime(LocalDateTime.now());
            reportMapper.updateById(report);

            log.info("报告生成完成: id={}, path={}", reportId, filePath);
            return reportId;

        } catch (Exception e) {
            log.error("报告生成失败: id={}", reportId, e);
            report.setStatus("FAILED");
            report.setErrorMessage(e.getMessage());
            report.setUpdateTime(LocalDateTime.now());
            reportMapper.updateById(report);
            throw new RuntimeException("报告生成失败: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Report> getReportList(int page, int size) {
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Report::getCreateTime);

        // 使用 MyBatis-Plus 分页，防止 SQL 注入
        Page<Report> pager = new Page<>(page, size);
        IPage<Report> result = reportMapper.selectPage(pager, wrapper);

        // 转换格式字段
        return result.getRecords().stream().map(r -> {
            if ("COMPLETED".equals(r.getStatus())) {
                r.setStatus("已完成");
            } else if ("GENERATING".equals(r.getStatus())) {
                r.setStatus("生成中");
            } else if ("FAILED".equals(r.getStatus())) {
                r.setStatus("失败");
            }
            return r;
        }).collect(Collectors.toList());
    }

    @Override
    public Report getReportById(Long id) {
        return reportMapper.selectById(id);
    }

    @Override
    public String downloadReport(Long id) {
        Report report = reportMapper.selectById(id);
        if (report == null) {
            throw new RuntimeException("报告不存在");
        }
        if (!"COMPLETED".equals(report.getStatus())) {
            throw new RuntimeException("报告未生成完成");
        }
        return report.getFilePath();
    }

    @Override
    public void deleteReport(Long id) {
        Report report = reportMapper.selectById(id);
        if (report != null && report.getFilePath() != null) {
            try {
                Files.deleteIfExists(Paths.get(report.getFilePath()));
            } catch (IOException e) {
                log.warn("删除报告文件失败: {}", report.getFilePath(), e);
            }
        }
        reportMapper.deleteById(id);
    }

    @Override
    public Map<String, Object> getReportStats() {
        List<Report> allReports = reportMapper.selectList(null);

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", allReports.size());
        stats.put("completed", allReports.stream().filter(r -> "COMPLETED".equals(r.getStatus())).count());
        stats.put("generating", allReports.stream().filter(r -> "GENERATING".equals(r.getStatus())).count());
        stats.put("failed", allReports.stream().filter(r -> "FAILED".equals(r.getStatus())).count());

        // 按类型统计
        Map<String, Long> byType = new LinkedHashMap<>();
        byType.put("日报", allReports.stream().filter(r -> "DAILY".equals(r.getType())).count());
        byType.put("周报", allReports.stream().filter(r -> "WEEKLY".equals(r.getType())).count());
        byType.put("月报", allReports.stream().filter(r -> "MONTHLY".equals(r.getType())).count());
        byType.put("专题", allReports.stream().filter(r -> "TOPIC".equals(r.getType())).count());
        stats.put("byType", byType);

        return stats;
    }

    private String buildReportTitle(String type, LocalDateTime startDate, LocalDateTime endDate) {
        String typeName = switch (type) {
            case "DAILY" -> "舆情日报";
            case "WEEKLY" -> "舆情周报";
            case "MONTHLY" -> "舆情月报";
            case "TOPIC" -> "舆情专题报告";
            default -> "舆情报告";
        };

        String dateRange = "";
        if (startDate != null && endDate != null) {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            dateRange = startDate.format(fmt) + " 至 " + endDate.format(fmt);
        }

        return typeName + (dateRange.isEmpty() ? "" : "（" + dateRange + "）");
    }

    private List<SentimentData> querySentimentData(String keywords, String sources,
                                                   LocalDateTime startDate, LocalDateTime endDate) {
        // 使用 sentimentService.search 进行查询
        // 简化实现，直接从数据库查询
        LambdaQueryWrapper<SentimentData> wrapper = new LambdaQueryWrapper<>();

        if (keywords != null && !keywords.isBlank()) {
            wrapper.like(SentimentData::getTitle, keywords)
                    .or()
                    .like(SentimentData::getContent, keywords);
        }

        if (sources != null && !sources.isBlank()) {
            List<String> sourceList = Arrays.asList(sources.split(","));
            wrapper.in(SentimentData::getSource, sourceList);
        }

        if (startDate != null) {
            wrapper.ge(SentimentData::getPublishTime, startDate);
        }

        if (endDate != null) {
            wrapper.le(SentimentData::getPublishTime, endDate);
        }

        wrapper.orderByDesc(SentimentData::getPublishTime).last("LIMIT 1000");

        return sentimentDataMapper.selectList(wrapper);
    }

    private String generateReportFile(Long reportId, String type, String format,
                                      List<SentimentData> dataList,
                                      LocalDateTime startDate, LocalDateTime endDate) throws IOException {
        // 确保目录存在
        Path dirPath = Paths.get(REPORT_DIR);
        if (!Files.exists(dirPath)) {
            Files.createDirectories(dirPath);
        }

        String fileName = String.format("report_%d_%s.%s",
                reportId,
                LocalDateTime.now().format(FILE_DATE_FORMAT),
                format.toLowerCase());
        String filePath = REPORT_DIR + fileName;

        if ("EXCEL".equalsIgnoreCase(format)) {
            generateExcelReport(filePath, type, dataList, startDate, endDate);
        } else if ("PDF".equalsIgnoreCase(format)) {
            // PDF生成暂用简单实现
            generateExcelReport(filePath, type, dataList, startDate, endDate);
        }

        return filePath;
    }

    private void generateExcelReport(String filePath, String type,
                                     List<SentimentData> dataList,
                                     LocalDateTime startDate, LocalDateTime endDate) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            // Sheet 1: 舆情数据
            Sheet dataSheet = workbook.createSheet("舆情数据");
            createDataSheet(dataSheet, dataList);

            // Sheet 2: 统计概览
            Sheet statsSheet = workbook.createSheet("统计概览");
            createStatsSheet(statsSheet, dataList, startDate, endDate);

            // Sheet 3: 情感分布
            Sheet sentimentSheet = workbook.createSheet("情感分布");
            createSentimentSheet(sentimentSheet, dataList);

            // 保存文件
            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }
        }
    }

    private void createDataSheet(Sheet sheet, List<SentimentData> dataList) {
        // 表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"序号", "标题", "来源", "情感", "情感分数", "风险等级", "发布时间", "URL"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(createHeaderStyle(sheet.getWorkbook()));
        }

        // 数据行
        int rowNum = 1;
        for (SentimentData data : dataList) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(rowNum - 1);
            row.createCell(1).setCellValue(data.getTitle() != null ? data.getTitle() : "");
            row.createCell(2).setCellValue(data.getSource() != null ? data.getSource() : "");
            row.createCell(3).setCellValue(data.getSentiment() != null ? data.getSentiment() : "");
            row.createCell(4).setCellValue(data.getSentimentScore() != null ?
                    data.getSentimentScore().doubleValue() : 0);
            row.createCell(5).setCellValue(data.getRiskLevel() != null ? data.getRiskLevel() : "");
            row.createCell(6).setCellValue(data.getPublishTime() != null ?
                    data.getPublishTime().toString() : "");
            row.createCell(7).setCellValue(data.getUrl() != null ? data.getUrl() : "");
        }

        // 设置列宽
        sheet.setColumnWidth(0, 2000);
        sheet.setColumnWidth(1, 8000);
        sheet.setColumnWidth(2, 3000);
        sheet.setColumnWidth(3, 3000);
        sheet.setColumnWidth(4, 3000);
        sheet.setColumnWidth(5, 3000);
        sheet.setColumnWidth(6, 5000);
        sheet.setColumnWidth(7, 8000);
    }

    private void createStatsSheet(Sheet sheet, List<SentimentData> dataList,
                                  LocalDateTime startDate, LocalDateTime endDate) {
        int row = 0;

        // 报告基本信息
        Row titleRow = sheet.createRow(row++);
        titleRow.createCell(0).setCellValue("舆情分析报告");
        titleRow.getCell(0).setCellStyle(createTitleStyle(sheet.getWorkbook()));

        row++;

        // 数据概览
        Row totalRow = sheet.createRow(row++);
        totalRow.createCell(0).setCellValue("数据总量");
        totalRow.createCell(1).setCellValue(dataList.size());

        long positiveCount = dataList.stream()
                .filter(d -> "POSITIVE".equalsIgnoreCase(d.getSentiment())).count();
        long negativeCount = dataList.stream()
                .filter(d -> "NEGATIVE".equalsIgnoreCase(d.getSentiment())).count();
        long neutralCount = dataList.stream()
                .filter(d -> "NEUTRAL".equalsIgnoreCase(d.getSentiment())).count();

        Row positiveRow = sheet.createRow(row++);
        positiveRow.createCell(0).setCellValue("正面舆情");
        positiveRow.createCell(1).setCellValue(positiveCount);

        Row negativeRow = sheet.createRow(row++);
        negativeRow.createCell(0).setCellValue("负面舆情");
        negativeRow.createCell(1).setCellValue(negativeCount);

        Row neutralRow = sheet.createRow(row++);
        neutralRow.createCell(0).setCellValue("中性舆情");
        neutralRow.createCell(1).setCellValue(neutralCount);

        // 设置列宽
        sheet.setColumnWidth(0, 4000);
        sheet.setColumnWidth(1, 3000);
    }

    private void createSentimentSheet(Sheet sheet, List<SentimentData> dataList) {
        // 按情感分类统计
        Map<String, Long> sentimentCount = new LinkedHashMap<>();
        sentimentCount.put("正面", dataList.stream()
                .filter(d -> "POSITIVE".equalsIgnoreCase(d.getSentiment())).count());
        sentimentCount.put("中性", dataList.stream()
                .filter(d -> "NEUTRAL".equalsIgnoreCase(d.getSentiment())).count());
        sentimentCount.put("负面", dataList.stream()
                .filter(d -> "NEGATIVE".equalsIgnoreCase(d.getSentiment())).count());

        // 表头
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("情感类型");
        headerRow.createCell(1).setCellValue("数量");
        headerRow.createCell(2).setCellValue("占比");
        for (int i = 0; i < 3; i++) {
            headerRow.getCell(i).setCellStyle(createHeaderStyle(sheet.getWorkbook()));
        }

        int rowNum = 1;
        int total = dataList.size();
        for (Map.Entry<String, Long> entry : sentimentCount.entrySet()) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(entry.getKey());
            row.createCell(1).setCellValue(entry.getValue());
            row.createCell(2).setCellValue(total > 0 ?
                    String.format("%.2f%%", entry.getValue() * 100.0 / total) : "0%");
        }

        sheet.setColumnWidth(0, 4000);
        sheet.setColumnWidth(1, 3000);
        sheet.setColumnWidth(2, 3000);
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private CellStyle createTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 16);
        style.setFont(font);
        return style;
    }
}