package com.zhiyu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhiyu.entity.config.SysConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 系统配置Mapper
 */
@Mapper
public interface SysConfigMapper extends BaseMapper<SysConfig> {

    /**
     * 根据类型查询配置列表
     */
    @Select("SELECT * FROM sys_config WHERE config_type = #{configType} AND deleted = 0 AND status = 1 ORDER BY sort_order")
    List<SysConfig> findByType(@Param("configType") String configType);

    /**
     * 根据键查询单个配置
     */
    @Select("SELECT * FROM sys_config WHERE config_key = #{configKey} AND deleted = 0")
    SysConfig findByKey(@Param("configKey") String configKey);

    /**
     * 获取所有启用的配置
     */
    @Select("SELECT * FROM sys_config WHERE deleted = 0 AND status = 1 ORDER BY config_type, sort_order")
    List<SysConfig> findAllEnabled();

    /**
     * 根据键前缀查询 (用于获取某个模块的所有配置)
     */
    @Select("SELECT * FROM sys_config WHERE config_key LIKE CONCAT(#{prefix}, '%') AND deleted = 0 AND status = 1")
    List<SysConfig> findByKeyPrefix(@Param("prefix") String prefix);
}
