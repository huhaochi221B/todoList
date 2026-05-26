package com.todolist.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.todolist.constant.RedisConstants;
import com.todolist.dto.response.ApiResponse;
import com.todolist.utils.RedisUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.concurrent.TimeUnit;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private final RedisUtils redisUtils;
    private final ObjectMapper objectMapper;

    public RateLimitInterceptor(RedisUtils redisUtils, ObjectMapper objectMapper) {
        this.redisUtils = redisUtils;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        String path = request.getRequestURI();
        Long userId = getCurrentUserId();

        // Determine rate limit config
        int maxRequests;
        int windowSeconds;
        String keySuffix;

        if (path.startsWith("/api/ai/generation-status")) {
            maxRequests = 120;
            windowSeconds = 60; // 120/min for polling
            keySuffix = "ai:status";
        } else if (path.startsWith("/api/ai")) {
            maxRequests = 20;
            windowSeconds = 3600; // 20/hour for generation
            keySuffix = "ai:generate";
        } else if (path.startsWith("/api/auth/login")) {
            maxRequests = 10;
            windowSeconds = 60;
            String ip = request.getRemoteAddr();
            String key = RedisConstants.RATE_LIMIT_IP_PREFIX + ip + ":login";
            return checkRateLimit(key, maxRequests, windowSeconds, response);
        } else if (path.startsWith("/api/auth/register")) {
            maxRequests = 3;
            windowSeconds = 3600; // 1 hour
            String ip = request.getRemoteAddr();
            String key = RedisConstants.RATE_LIMIT_IP_PREFIX + ip + ":register";
            return checkRateLimit(key, maxRequests, windowSeconds, response);
        } else {
            maxRequests = 100;
            windowSeconds = 60;
            keySuffix = "general";
        }

        String key = RedisConstants.RATE_LIMIT_PREFIX + userId + ":" + keySuffix;
        return checkRateLimit(key, maxRequests, windowSeconds, response);
    }

    private boolean checkRateLimit(String key, int maxRequests, int windowSeconds,
                                   HttpServletResponse response) throws Exception {
        long count = redisUtils.increment(key, 1);
        if (count == 1) {
            redisUtils.expire(key, windowSeconds, TimeUnit.SECONDS);
        }

        if (count > maxRequests) {
            response.setStatus(429);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            ApiResponse<?> apiResponse = ApiResponse.error(6002, "Rate limit exceeded. Try again later.");
            response.getWriter().write(objectMapper.writeValueAsString(apiResponse));
            return false;
        }

        return true;
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getDetails() instanceof Long) {
            return (Long) auth.getDetails();
        }
        return 0L;
    }
}
