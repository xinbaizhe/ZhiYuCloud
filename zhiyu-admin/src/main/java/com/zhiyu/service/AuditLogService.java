package com.zhiyu.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 审计日志服务
 * 记录关键安全事件
 */
@Slf4j
@Service
public class AuditLogService {

    // 审计日志类别
    public static final String CATEGORY_LOGIN = "LOGIN";
    public static final String CATEGORY_LOGOUT = "LOGOUT";
    public static final String CATEGORY_CONFIG_CHANGE = "CONFIG_CHANGE";
    public static final String CATEGORY_SENSITIVE_OPERATION = "SENSITIVE_OPERATION";
    public static final String CATEGORY_SECURITY = "SECURITY";
    public static final String CATEGORY_ERROR = "ERROR";

    // 审计日志级别
    public static final String LEVEL_INFO = "INFO";
    public static final String LEVEL_WARN = "WARN";
    public static final String LEVEL_ERROR = "ERROR";

    // 内存审计日志（生产环境应持久化到数据库）
    private final ConcurrentHashMap<Long, AuditLogEntry> auditLogs = new ConcurrentHashMap<>();
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 记录审计日志
     */
    public void log(String category, String level, String message, String username, String ip, Object... details) {
        AuditLogEntry entry = new AuditLogEntry();
        entry.id = System.currentTimeMillis();
        entry.timestamp = LocalDateTime.now().format(formatter);
        entry.category = category;
        entry.level = level;
        entry.message = message;
        entry.username = username;
        entry.ip = ip;
        entry.details = details;

        // 存入内存（限制大小，防止内存溢出）
        if (auditLogs.size() > 10000) {
            // 清理最旧的条目，只保留最新的10000条
            auditLogs.entrySet().stream()
                    .sorted((e1, e2) -> Long.compare(e2.getKey(), e1.getKey()))
                    .skip(10000)
                    .forEach(e -> auditLogs.remove(e.getKey()));
        }

        auditLogs.put(entry.id, entry);

        // 根据级别输出到日志
        String logMessage = buildLogMessage(entry);
        switch (level) {
            case LEVEL_WARN -> log.warn(logMessage);
            case LEVEL_ERROR -> log.error(logMessage);
            default -> log.info(logMessage);
        }
    }

    /**
     * 记录登录成功
     */
    public void logLoginSuccess(String username, String ip) {
        log(CATEGORY_LOGIN, LEVEL_INFO, "用户登录成功", username, ip);
    }

    /**
     * 记录登录失败
     */
    public void logLoginFail(String username, String ip, String reason) {
        log(CATEGORY_LOGIN, LEVEL_WARN, "用户登录失败: " + reason, username, ip);
    }

    /**
     * 记录登出
     */
    public void logLogout(String username, String ip) {
        log(CATEGORY_LOGOUT, LEVEL_INFO, "用户登出", username, ip);
    }

    /**
     * 记录配置变更
     */
    public void logConfigChange(String username, String ip, String configKey, String oldValue, String newValue) {
        log(CATEGORY_CONFIG_CHANGE, LEVEL_WARN, String.format("配置变更: %s [%s -> %s]", configKey, oldValue, newValue), username, ip);
    }

    /**
     * 记录敏感操作
     */
    public void logSensitiveOperation(String username, String ip, String operation) {
        log(CATEGORY_SENSITIVE_OPERATION, LEVEL_WARN, "敏感操作: " + operation, username, ip);
    }

    /**
     * 记录安全事件
     */
    public void logSecurityEvent(String level, String message, String username, String ip) {
        log(CATEGORY_SECURITY, level, "安全事件: " + message, username, ip);
    }

    /**
     * 构建日志消息
     */
    private String buildLogMessage(AuditLogEntry entry) {
        StringBuilder sb = new StringBuilder();
        sb.append("【审计日志】");
        sb.append("[").append(entry.category).append("]");
        sb.append("[").append(entry.level).append("]");
        sb.append(" 时间: ").append(entry.timestamp);
        sb.append(" 用户: ").append(entry.username);
        sb.append(" IP: ").append(entry.ip);
        sb.append(" 消息: ").append(entry.message);
        return sb.toString();
    }

    /**
     * 获取最近的审计日志
     */
    public java.util.List<AuditLogEntry> getRecentLogs(int limit) {
        return auditLogs.values().stream()
                .sorted((e1, e2) -> Long.compare(e2.id, e1.id))
                .limit(limit)
                .toList();
    }

    /**
     * 审计日志条目
     */
    public static class AuditLogEntry {
        public long id;
        public String timestamp;
        public String category;
        public String level;
        public String message;
        public String username;
        public String ip;
        public Object[] details;
    }
}
