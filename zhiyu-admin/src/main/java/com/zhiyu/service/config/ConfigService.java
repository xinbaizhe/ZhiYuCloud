package com.zhiyu.service.config;

import com.zhiyu.common.dto.SysConfigDTO;

import java.util.List;
import java.util.Map;

/**
 * 配置服务接口
 */
public interface ConfigService {

    /**
     * 获取所有配置(按分类分组)
     */
    List<SysConfigDTO.ConfigCategoryDTO> getAllConfigsGrouped();

    /**
     * 根据类型获取配置
     */
    List<SysConfigDTO.ConfigItem> getConfigsByType(String configType);

    /**
     * 获取单个配置值
     */
    String getConfigValue(String configKey);

    /**
     * 获取配置值(带默认值)
     */
    String getConfigValue(String configKey, String defaultValue);

    /**
     * 获取多个配置(键值对)
     */
    Map<String, String> getConfigsByPrefix(String prefix);

    /**
     * 更新单个配置
     */
    void updateConfig(String configKey, String configValue);

    /**
     * 批量更新配置
     */
    void batchUpdateConfigs(List<SysConfigDTO.UpdateConfigRequest> configs);

    /**
     * 获取配置历史
     */
    List<SysConfigDTO.ConfigHistoryDTO> getConfigHistory(String configKey, int limit);

    /**
     * 刷新配置缓存(从数据库重新加载)
     */
    void refreshConfigCache();

    /**
     * 动态生效配置(通知相关模块配置已变更)
     */
    void notifyConfigChange(String configKey, String configValue);
}
