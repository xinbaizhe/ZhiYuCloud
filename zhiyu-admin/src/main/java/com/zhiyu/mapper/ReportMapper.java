package com.zhiyu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhiyu.entity.Report;
import org.apache.ibatis.annotations.Mapper;

/**
 * 报告Mapper
 */
@Mapper
public interface ReportMapper extends BaseMapper<Report> {
}