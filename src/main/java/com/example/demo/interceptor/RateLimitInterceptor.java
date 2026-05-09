package com.example.demo.interceptor;

import com.example.demo.annotation.RateLimit;
import com.example.demo.common.BusinessException;
import com.example.demo.common.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.List;

/**
 * 限流拦截器（基于 Redis 的分布式限流）
 * 通过 IP + 方法名作为 key，使用 Lua 脚本保证原子性
 */
@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private DefaultRedisScript<Long> rateLimitScript;

    private static final String RATE_LIMIT_PREFIX = "rate_limit:";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        RateLimit rateLimit = handlerMethod.getMethodAnnotation(RateLimit.class);
        if (rateLimit == null) {
            return true;
        }
        String clientIp = getClientIp(request);
        String methodName = handlerMethod.getMethod().getName();
        String key = RATE_LIMIT_PREFIX + clientIp + ":" + methodName;
        int maxRequests = rateLimit.maxRequests();
        int timeWindow = rateLimit.timeWindow();

        Long result = stringRedisTemplate.execute(
                rateLimitScript,
                List.of(key),
                String.valueOf(timeWindow),
                String.valueOf(maxRequests)
        );
        if (result != null && result == -1) {
            throw new BusinessException(ResultCode.TOO_MANY_REQUEST);
        }
        return true;
    }

    /**
     * 获取客户端真实 IP（支持代理和 IPv6 转 IPv4）
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0];
        }
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            ip = "127.0.0.1";
        }
        return ip == null ? "" : ip;
    }
}
