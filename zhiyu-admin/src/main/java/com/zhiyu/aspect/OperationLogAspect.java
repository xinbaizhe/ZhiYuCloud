package com.zhiyu.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhiyu.common.annotation.OperLog;
import com.zhiyu.entity.OperationLog;
import com.zhiyu.mapper.OperationLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 操作日志切面
 * 拦截标注了@OperLog注解的方法，记录操作日志
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final OperationLogMapper operationLogMapper;

    private static final ObjectMapper JSON_MAPPER = new ObjectMapper();

    /**
     * 定义切点：所有标注了@OperLog注解的方法
     */
    @Pointcut("@annotation(com.zhiyu.common.annotation.OperLog)")
    public void operationLogPointcut() {
    }

    /**
     * 环绕通知
     */
    @Around("operationLogPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        // 获取请求信息
        HttpServletRequest request = getRequest();
        if (request == null) {
            return joinPoint.proceed();
        }

        // 获取注解和方法信息
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OperLog annotation = method.getAnnotation(OperLog.class);
        if (annotation == null) {
            return joinPoint.proceed();
        }

        // 构建日志对象
        OperationLog operationLog = buildOperationLog(joinPoint, request, annotation);

        Object result = null;
        try {
            result = joinPoint.proceed();
            // 执行成功
            operationLog.setStatus(1);
            operationLog.setResponseStatus(200);
            if (annotation.logResult() && result != null) {
                operationLog.setResponseResult(truncate(JSON_MAPPER.writeValueAsString(result), 2000));
            }
            return result;
        } catch (Throwable e) {
            // 执行异常
            operationLog.setStatus(0);
            operationLog.setErrorMessage(truncate(e.getMessage(), 500));
            operationLog.setResponseStatus(500);
            throw e;
        } finally {
            // 计算耗时
            operationLog.setCostTime(System.currentTimeMillis() - startTime);
            // 保存日志
            try {
                operationLogMapper.insert(operationLog);
            } catch (Exception e) {
                log.error("保存操作日志失败", e);
            }
        }
    }

    private OperationLog buildOperationLog(ProceedingJoinPoint joinPoint, HttpServletRequest request,
                                           OperLog annotation) {
        OperationLog operationLog = new OperationLog();
        operationLog.setCreateTime(LocalDateTime.now());

        // 获取当前用户信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            operationLog.setUsername(authentication.getName());
        }

        // 请求信息
        operationLog.setMethod(joinPoint.getSignature().toShortString());
        operationLog.setRequestUrl(request.getRequestURI());
        operationLog.setRequestMethod(request.getMethod());
        operationLog.setIp(getClientIp(request));
        operationLog.setIpLocation("");
        operationLog.setUserAgent(truncate(request.getHeader("User-Agent"), 500));

        // 操作描述
        String operationDesc = annotation.value();
        if (operationDesc.isEmpty()) {
            operationDesc = annotation.module();
        }
        if (operationDesc.isEmpty()) {
            operationDesc = joinPoint.getSignature().getName();
        }
        operationLog.setOperation(operationDesc);

        // 请求参数
        if (annotation.logParams()) {
            Map<String, Object> params = new HashMap<>();
            // 获取方法参数名
            MethodSignature sig = (MethodSignature) joinPoint.getSignature();
            String[] paramNames = sig.getParameterNames();
            Object[] args = joinPoint.getArgs();
            if (paramNames != null && args != null) {
                for (int i = 0; i < paramNames.length; i++) {
                    // 排除HttpServletRequest和HttpServletResponse
                    if (args[i] instanceof jakarta.servlet.http.HttpServletRequest
                            || args[i] instanceof jakarta.servlet.http.HttpServletResponse) {
                        continue;
                    }
                    try {
                        params.put(paramNames[i], JSON_MAPPER.writeValueAsString(args[i]));
                    } catch (Exception e) {
                        params.put(paramNames[i], args[i].toString());
                    }
                }
            }
            if (!params.isEmpty()) {
                try {
                    operationLog.setRequestParams(truncate(JSON_MAPPER.writeValueAsString(params), 2000));
                } catch (Exception e) {
                    log.warn("序列化请求参数失败", e);
                }
            }
        }

        // 请求体
        if (annotation.logBody()) {
            MethodSignature sig = (MethodSignature) joinPoint.getSignature();
            Object[] args = joinPoint.getArgs();
            if (args != null && args.length > 0) {
                for (Object arg : args) {
                    if (arg instanceof jakarta.servlet.http.HttpServletRequest
                            || arg instanceof jakarta.servlet.http.HttpServletResponse) {
                        continue;
                    }
                    try {
                        operationLog.setRequestBody(truncate(JSON_MAPPER.writeValueAsString(arg), 2000));
                        break;
                    } catch (Exception e) {
                        // ignore
                    }
                }
            }
        }

        return operationLog;
    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多级代理时取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    private String truncate(String str, int maxLength) {
        if (str == null) {
            return null;
        }
        return str.length() > maxLength ? str.substring(0, maxLength) : str;
    }
}
