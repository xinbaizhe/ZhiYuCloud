package com.zhiyu.service.config.impl;

import com.zhiyu.common.dto.SysConfigDTO;
import com.zhiyu.entity.config.ConfigCategory;
import com.zhiyu.entity.config.SysConfig;
import com.zhiyu.mapper.ConfigCategoryMapper;
import com.zhiyu.mapper.SysConfigMapper;
import com.zhiyu.service.config.ConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 配置服务实现
 * 支持动态配置更新，无需重启服务
 */
@Slf4j
@Service
public class ConfigServiceImpl implements ConfigService {

    private final SysConfigMapper sysConfigMapper;
    private final ConfigCategoryMapper configCategoryMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * 配置本地缓存 (Guava/Caffeine可替换为Redis)
     * Key: configKey, Value: configValue
     */
    private final Map<String, String> configCache = new ConcurrentHashMap<>();

    private static final String CONFIG_CACHE_PREFIX = "sys:config:";
    private static final String CONFIG_HISTORY_KEY = "sys:config:history:";

    @Value("${spring.application.name:zhiyu-admin}")
    private String applicationName;

    public ConfigServiceImpl(
            SysConfigMapper sysConfigMapper,
            ConfigCategoryMapper configCategoryMapper,
            RedisTemplate<String, Object> redisTemplate,
            ApplicationEventPublisher eventPublisher) {
        this.sysConfigMapper = sysConfigMapper;
        this.configCategoryMapper = configCategoryMapper;
        this.redisTemplate = redisTemplate;
        this.eventPublisher = eventPublisher;
    }

    @PostConstruct
    public void init() {
        // 启动时加载配置到缓存
        refreshConfigCache();
        log.info("配置服务初始化完成，已加载 {} 条配置", configCache.size());
    }

    @Override
    public List<SysConfigDTO.ConfigCategoryDTO> getAllConfigsGrouped() {
        // 获取所有分类
        List<ConfigCategory> categories = configCategoryMapper.findAllEnabled();

        // 获取所有配置
        List<SysConfig> allConfigs = sysConfigMapper.findAllEnabled();

        // 按分类分组
        Map<Long, List<SysConfig>> configsByCategory = allConfigs.stream()
                .filter(c -> c.getCategoryId() != null)
                .collect(Collectors.groupingBy(SysConfig::getCategoryId));

        return categories.stream()
                .map(cat -> SysConfigDTO.ConfigCategoryDTO.builder()
                        .id(cat.getId())
                        .categoryKey(cat.getCategoryKey())
                        .categoryName(cat.getCategoryName())
                        .description(cat.getDescription())
                        .sortOrder(cat.getSortOrder())
                        .configs(convertToItems(configsByCategory.getOrDefault(cat.getId(), Collections.emptyList())))
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<SysConfigDTO.ConfigItem> getConfigsByType(String configType) {
        List<SysConfig> configs = sysConfigMapper.findByType(configType);
        return convertToItems(configs);
    }

    @Override
    public String getConfigValue(String configKey) {
        // 先查缓存
        String value = configCache.get(configKey);
        if (value != null) {
            return value;
        }

        // 缓存未命中，查数据库
        SysConfig config = sysConfigMapper.findByKey(configKey);
        if (config != null && config.getStatus() == 1) {
            value = config.getConfigValue();
            configCache.put(configKey, value);
            return value;
        }

        return null;
    }

    @Override
    public String getConfigValue(String configKey, String defaultValue) {
        String value = getConfigValue(configKey);
        return value != null ? value : defaultValue;
    }

    @Override
    public Map<String, String> getConfigsByPrefix(String prefix) {
        Map<String, String> result = new HashMap<>();

        // 从缓存中获取所有匹配的键值对
        configCache.entrySet().stream()
                .filter(e -> e.getKey().startsWith(prefix))
                .forEach(e -> result.put(e.getKey(), e.getValue()));

        // 如果缓存为空，从数据库加载
        if (result.isEmpty()) {
            List<SysConfig> configs = sysConfigMapper.findByKeyPrefix(prefix);
            configs.forEach(c -> {
                configCache.put(c.getConfigKey(), c.getConfigValue());
                result.put(c.getConfigKey(), c.getConfigValue());
            });
        }

        return result;
    }

    @Override
    @Transactional
    public void updateConfig(String configKey, String configValue) {
        log.info("更新配置: {} = {}", configKey, configValue);

        // 获取旧值
        String oldValue = getConfigValue(configKey);

        // 更新数据库
        SysConfig config = sysConfigMapper.findByKey(configKey);
        if (config == null) {
            throw new RuntimeException("配置不存在: " + configKey);
        }

        config.setConfigValue(configValue);
        config.setUpdateTime(LocalDateTime.now());
        sysConfigMapper.updateById(config);

        // 更新缓存
        configCache.put(configKey, configValue);

        // 保存历史记录
        saveConfigHistory(config.getId(), configKey, oldValue, configValue, "update");

        // 如果是动态配置，通知相关模块
        if (config.getIsDynamic() == 1) {
            notifyConfigChange(configKey, configValue);
        }

        log.info("配置更新成功: {}", configKey);
    }

    @Override
    @Transactional
    public void batchUpdateConfigs(List<SysConfigDTO.UpdateConfigRequest> configs) {
        for (SysConfigDTO.UpdateConfigRequest request : configs) {
            updateConfig(request.getConfigKey(), request.getConfigValue());
        }
    }

    @Override
    public List<SysConfigDTO.ConfigHistoryDTO> getConfigHistory(String configKey, int limit) {
        String historyKey = CONFIG_HISTORY_KEY + configKey;
        List<Object> history = redisTemplate.opsForList().range(historyKey, 0, limit - 1);

        if (history == null || history.isEmpty()) {
            return Collections.emptyList();
        }

        return history.stream()
                .map(obj -> (Map<String, Object>) obj)
                .map(map -> SysConfigDTO.ConfigHistoryDTO.builder()
                        .configKey((String) map.get("configKey"))
                        .oldValue((String) map.get("oldValue"))
                        .newValue((String) map.get("newValue"))
                        .changeType((String) map.get("changeType"))
                        .operator((String) map.get("operator"))
                        .changeTime(LocalDateTime.now())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public void refreshConfigCache() {
        log.info("刷新配置缓存...");
        configCache.clear();

        List<SysConfig> configs = sysConfigMapper.findAllEnabled();
        configs.forEach(c -> configCache.put(c.getConfigKey(), c.getConfigValue()));

        log.info("配置缓存刷新完成，共 {} 条配置", configCache.size());
    }

    @Override
    public void notifyConfigChange(String configKey, String configValue) {
        log.info("配置变更通知: {} = {}", configKey, configValue);

        // 发送Spring事件，让监听器处理
        eventPublisher.publishEvent(new ConfigChangeEvent(this, configKey, configValue));
    }

    /**
     * 配置变更事件
     */
    public static class ConfigChangeEvent extends org.springframework.context.ApplicationEvent {
        private final String configKey;
        private final String configValue;

        public ConfigChangeEvent(Object source, String configKey, String configValue) {
            super(source);
            this.configKey = configKey;
            this.configValue = configValue;
        }

        public String getConfigKey() { return configKey; }
        public String getConfigValue() { return configValue; }
    }

    /**
     * 保存配置历史
     */
    private void saveConfigHistory(Long configId, String configKey, String oldValue, String newValue, String changeType) {
        try {
            Map<String, Object> history = new HashMap<>();
            history.put("configId", configId);
            history.put("configKey", configKey);
            history.put("oldValue", oldValue);
            history.put("newValue", newValue);
            history.put("changeType", changeType);
            history.put("operator", "system"); // TODO: 从SecurityContext获取
            history.put("changeTime", System.currentTimeMillis());

            String historyKey = CONFIG_HISTORY_KEY + configKey;
            redisTemplate.opsForList().leftPush(historyKey, history);
            redisTemplate.opsForList().trim(historyKey, 0, 99); // 只保留最近100条
        } catch (Exception e) {
            log.warn("保存配置历史失败: {}", e.getMessage());
        }
    }

    /**
     * 转换为DTO列表
     */
    private List<SysConfigDTO.ConfigItem> convertToItems(List<SysConfig> configs) {
        return configs.stream()
                .map(c -> SysConfigDTO.ConfigItem.builder()
                        .id(c.getId())
                        .configKey(c.getConfigKey())
                        .configValue(c.getIsEncrypted() == 1 ? "******" : c.getConfigValue())
                        .configType(c.getConfigType())
                        .categoryId(c.getCategoryId())
                        .dataType(c.getDataType())
                        .description(c.getDescription())
                        .validValues(c.getValidValues())
                        .isEncrypted(c.getIsEncrypted())
                        .isDynamic(c.getIsDynamic())
                        .status(c.getStatus())
                        .updateTime(c.getUpdateTime())
                        .build())
                .collect(Collectors.toList());
    }
}
