package com.ecommerce.checkoutservice.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Sliding Window / Fixed-Window API Rate Limiter using Redis.
 * Limits checkout requests per user/IP within a defined window.
 */
@Component
public class RateLimiterService {

    private static final Logger log = LoggerFactory.getLogger(RateLimiterService.class);

    @Autowired(required = false)
    private StringRedisTemplate redisTemplate;

    public boolean isAllowed(String key, int maxRequests, int windowSeconds) {
        if (redisTemplate == null) return true;
        try {
            String redisKey = "rate_limit:" + key;
            Long count = redisTemplate.opsForValue().increment(redisKey);
            if (count != null && count == 1) {
                redisTemplate.expire(redisKey, Duration.ofSeconds(windowSeconds));
            }
            return count != null && count <= maxRequests;
        } catch (Exception e) {
            log.warn("Rate limiter failed for key {}: {}. Allowing request gracefully.", key, e.getMessage());
            return true;
        }
    }
}
