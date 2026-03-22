package com.zhiyu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhiyu.entity.config.ConfigCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 配置分类Mapper
 */
@Mapper
public interface ConfigCategoryMapper extends BaseMapper<ConfigCategory> {

    /**
     * 获取所有启用的分类
     */
    @Select("SELECT * FROM config_category WHERE deleted = 0 AND status = 1 ORDER BY sort_order")
    List<ConfigCategory> findAllEnabled();
}
