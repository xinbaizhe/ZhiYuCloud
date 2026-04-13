package com.zhiyu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhiyu.entity.SentimentData;
import org.apache.ibatis.annotations.Mapper;

/**
 * 舆情数据Mapper - MySQL存储
 */
@Mapper
public interface SentimentDataMapper extends BaseMapper<SentimentData> {
}
