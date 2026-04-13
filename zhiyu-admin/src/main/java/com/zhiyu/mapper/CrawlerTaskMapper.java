package com.zhiyu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhiyu.entity.CrawlerTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 爬虫任务Mapper
 */
@Mapper
public interface CrawlerTaskMapper extends BaseMapper<CrawlerTask> {

    /**
     * 根据爬虫名称查询
     * @param spiderName 爬虫名称
     * @return 爬虫任务
     */
    @Select("SELECT * FROM crawler_task WHERE spider_name = #{spiderName} AND deleted = 0 LIMIT 1")
    CrawlerTask selectBySpiderName(String spiderName);
}
