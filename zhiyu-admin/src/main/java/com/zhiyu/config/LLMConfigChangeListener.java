package com.zhiyu.config;

import com.zhiyu.service.config.impl.ConfigServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * LLM配置变更监听器
 * 监听配置变更事件，动态更新LLM相关配置
 */
@Slf4j
@Component
public class LLMConfigChangeListener {

    /**
     * 监听配置变更事件
     */
    @EventListener
    @Order(1)
    public void onConfigChange(ConfigServiceImpl.ConfigChangeEvent event) {
        String configKey = event.getConfigKey();
        String configValue = event.getConfigValue();

        log.info("LLM配置变更监听: {} = {}", configKey, configValue);

        // 处理LLM相关配置变更
        if (configKey.startsWith("llm.")) {
            handleLLMConfigChange(configKey, configValue);
        }
    }

    /**
     * 处理LLM配置变更
     */
    private void handleLLMConfigChange(String configKey, String configValue) {
        if (configKey.equals("llm.default_provider")) {
            log.info("LLM默认Provider变更为: {}", configValue);
            // TODO: 更新LLMService的默认Provider

        } else if (configKey.equals("llm.enabled")) {
            log.info("LLM启用状态变更为: {}", configValue);
            // TODO: 更新LLMService的启用状态

        } else if (configKey.startsWith("llm.providers.")) {
            // 解析provider和具体配置项
            // 格式: llm.providers.{provider}.{property}
            String[] parts = configKey.split("\\.");
            if (parts.length >= 4) {
                String provider = parts[2];
                String property = parts[3];
                log.info("LLM Provider[{}] 配置[{}] 变更为: {}", provider, property, configValue);
                // TODO: 动态更新对应Provider的配置
            }
        }
    }
}
