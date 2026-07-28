package com.zhuolikang.exercise.config;

import com.zhuolikang.exercise.handler.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Collections;

/**
 * 分布式限流拦截器
 * 基于 Redis + IP + 请求URI 进行限流
 */
@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 获取客户端IP
        String ip = getClientIp(request);
        // 获取请求路径
        String uri = request.getRequestURI();
        // 构建限流Key
        String key = "rate:" + ip + ":" + uri;

        // 使用 Lua 脚本实现原子性限流
        String luaScript =
                "local key = KEYS[1] " +
                        "local maxRequests = tonumber(ARGV[1]) " +
                        "local windowSeconds = tonumber(ARGV[2]) " +
                        "local current = redis.call('get', key) " +
                        "if current and tonumber(current) >= maxRequests then " +
                        "    return 0 " +
                        "end " +
                        "local newCount = redis.call('incr', key) " +
                        "if newCount == 1 then " +
                        "    redis.call('expire', key, windowSeconds) " +
                        "end " +
                        "return 1";

        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setScriptText(luaScript);
        script.setResultType(Long.class);

        // 每分钟最多10次，过期时间60秒
        Long result = redisTemplate.execute(
                script,
                Collections.singletonList(key),
                "10",   // 最大请求数
                "60"    // 时间窗口（秒）
        );

        if (result == 0) {
            response.setStatus(429);
            response.setContentType("application/json;charset=UTF-8");
            throw new BusinessException("请求过于频繁，请稍后再试");
        }

        return true;
    }

    /**
     * 获取客户端真实IP
     * 考虑代理、负载均衡等情况
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 如果存在多个代理，取第一个IP（真实客户端IP）
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}