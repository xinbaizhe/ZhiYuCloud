package com.zhiyu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 报告实体
 * 存储报告元数据
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("report")
public class Report {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 报告标题
     */
    private String title;

    /**
     * 报告类型: DAILY/WEEKLY/MONTHLY/TOPIC
     */
    private String type;

    /**
     * 报告格式: PDF/EXCEL/WORD
     */
    private String format;

    /**
     * 文件路径
     */
    private String filePath;

    /**
     * 文件大小(字节)
     */
    private Long fileSize;

    /**
     * 报告状态: GENERATING/COMPLETED/FAILED
     */
    private String status;

    /**
     * 关键词(逗号分隔)
     */
    private String keywords;

    /**
     * 数据源(逗号分隔)
     */
    private String sources;

    /**
     * 开始日期
     */
    private LocalDateTime startDate;

    /**
     * 结束日期
     */
    private LocalDateTime endDate;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 创建人
     */
    private String creator;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除: 0=未删除, 1=已删除
     */
    @TableLogic
    private Integer deleted;
}