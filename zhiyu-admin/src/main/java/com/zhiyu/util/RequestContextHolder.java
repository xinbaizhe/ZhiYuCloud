package com.zhiyu.util;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 请求上下文持有器
 * 用于在Filter中设置客户端IP，供后续Service层获取
 */
public class RequestContextHolder {

    private static final String CLIENT_IP_KEY = "ZHIYU_CLIENT_IP";

    /**
     * 设置客户端真实IP
     */
    public static void setClientIp(String ip) {
        org.springframework.web.context.request.RequestContextHolder.getRequestAttributes()
            .setAttribute(CLIENT_IP_KEY, ip, 0);
    }

    /**
     * 获取客户端真实IP
     */
    public static String getClientIp() {
        Object ip = org.springframework.web.context.request.RequestContextHolder.getRequestAttributes()
            .getAttribute(CLIENT_IP_KEY, 0);
        return ip != null ? ip.toString() : null;
    }

    /**
     * 获取当前HttpServletRequest
     */
    public static HttpServletRequest getCurrentRequest() {
        org.springframework.web.context.request.ServletRequestAttributes attrs =
            (org.springframework.web.context.request.ServletRequestAttributes)
                org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
        return attrs != null ? attrs.getRequest() : null;
    }

    /**
     * 清除上下文
     */
    public static void clear() {
        org.springframework.web.context.request.RequestContextHolder.getRequestAttributes()
            .removeAttribute(CLIENT_IP_KEY, 0);
    }
}
