package com.zhiyu.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhiyu.common.result.Result;
import com.zhiyu.util.RequestContextHolder;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * 限流过滤器 - 防止API滥用和DDoS攻击
 */
@Slf4j
@Component
@Order(1)
public class RateLimitFilter extends OncePerRequestFilter {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    @Value("${security.rate-limit.enabled:true}")
    private boolean rateLimitEnabled;

    @Value("${security.rate-limit.login.max-requests:10}")
    private int loginMaxRequests;

    @Value("${security.rate-limit.login.window-seconds:60}")
    private int loginWindowSeconds;

    @Value("${security.rate-limit.api.max-requests:100}")
    private int apiMaxRequests;

    @Value("${security.rate-limit.api.window-seconds:60}")
    private int apiWindowSeconds;

    public RateLimitFilter(RedisTemplate<String, Object> redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        if (!rateLimitEnabled) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientIp = getClientIp(request);
        String requestUri = request.getRequestURI();

        // 设置客户端IP到上下文
        RequestContextHolder.setClientIp(clientIp);

        try {
            // 跳过静态资源和公开接口
            if (isPublicEndpoint(requestUri)) {
                filterChain.doFilter(request, response);
                return;
            }

            // 根据接口类型选择限流策略
            String rateLimitKey;
            int maxRequests;
            int windowSeconds;

            if (requestUri.contains("/api/auth/login") || requestUri.contains("/api/auth/register")) {
                rateLimitKey = "ratelimit:login:" + clientIp;
                maxRequests = loginMaxRequests;
                windowSeconds = loginWindowSeconds;
            } else {
                rateLimitKey = "ratelimit:api:" + clientIp;
                maxRequests = apiMaxRequests;
                windowSeconds = apiWindowSeconds;
            }

            // 检查限流
            if (!checkRateLimit(rateLimitKey, maxRequests, windowSeconds)) {
                log.warn("请求被限流: IP={}, URI={}, 超过{}次/{}秒", clientIp, requestUri, maxRequests, windowSeconds);
                writeRateLimitResponse(response, requestUri, maxRequests, windowSeconds);
                return;
            }

            filterChain.doFilter(request, response);

        } finally {
            RequestContextHolder.clear();
        }
    }

    /**
     * 检查限流 - 使用Lua脚本确保原子性
     */
    private boolean checkRateLimit(String key, int maxRequests, int windowSeconds) {
        try {
            // 使用Redis Lua脚本保证increment和expire的原子性
            String luaScript =
                "local current = redis.call('INCR', KEYS[1]) " +
                "if current == 1 then " +
                "    redis.call('EXPIRE', KEYS[1], ARGV[1]) " +
                "end " +
                "return current";

            Long currentCount = redisTemplate.execute(
                new org.springframework.data.redis.core.script.DefaultRedisScript<>(luaScript, Long.class),
                java.util.Collections.singletonList(key),
                String.valueOf(windowSeconds)
            );

            if (currentCount == null) {
                return true;
            }

            return currentCount <= maxRequests;
        } catch (Exception e) {
            log.error("限流检查异常: {}", e.getMessage());
            return true; // 失败时放行
        }
    }

    /**
     * 写入限流响应
     */
    private void writeRateLimitResponse(HttpServletResponse response, String uri, int maxRequests, int windowSeconds) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader("X-RateLimit-Limit", String.valueOf(maxRequests));
        response.setHeader("X-RateLimit-Remaining", "0");
        response.setHeader("X-RateLimit-Reset", String.valueOf(System.currentTimeMillis() / 1000 + windowSeconds));
        response.setHeader("Retry-After", String.valueOf(windowSeconds));

        Result<Void> result = Result.fail(429, "请求过于频繁，请稍后再试");
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }

    /**
     * 获取客户端真实IP
     */
    private String getClientIp(HttpServletRequest request) {
        // 优先从X-Forwarded-For获取（反向代理场景）
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(xForwardedFor)) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (StringUtils.hasText(xRealIp)) {
            return xRealIp;
        }

        String cdnIp = request.getHeader("CDN-IP");
        if (StringUtils.hasText(cdnIp)) {
            return cdnIp;
        }

        return request.getRemoteAddr();
    }

    /**
     * 判断是否为公开接口（不限流）
     */
    private boolean isPublicEndpoint(String uri) {
        return uri.contains("/swagger") ||
               uri.contains("/v3/api-docs") ||
               uri.contains("/doc.html") ||
               uri.contains("/actuator/health") ||
               uri.contains("/api/crawler/push") ||
               uri.contains("/api/crawler/heartbeat");
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return "OPTIONS".equalsIgnoreCase(request.getMethod());
    }
}
