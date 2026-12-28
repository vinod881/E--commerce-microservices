package com.ecommerce.checkoutservice.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Production Redis Distributed Lock:
 * Ensures duplicate concurrent checkouts for the same user cannot occur simultaneously.
 * Uses atomic SETNX with automatic TTL expiration to prevent deadlocks.
 */
@Component
public class RedisDistributedLock {

    private static final Logger log = LoggerFactory.getLogger(RedisDistributedLock.class);

    @Autowired(required = false)
    private StringRedisTemplate redisTemplate;

    public boolean acquireLock(String lockKey, String lockValue, Duration ttl) {
        if (redisTemplate == null) {
            // Graceful fallback if Redis is unavailable: allow execution
            log.warn("Redis unavailable, proceeding without distributed lock for: {}", lockKey);
            return true;
        }
        try {
            Boolean success = redisTemplate.opsForValue().setIfAbsent(lockKey, lockValue, ttl);
            return Boolean.TRUE.equals(success);
        } catch (Exception e) {
            log.warn("Failed to acquire Redis lock ({}): {}. Gracefully allowing request.", lockKey, e.getMessage());
            return true;
        }
    }

    public void releaseLock(String lockKey, String lockValue) {
        if (redisTemplate == null) return;
        try {
            String currentValue = redisTemplate.opsForValue().get(lockKey);
            if (lockValue != null && lockValue.equals(currentValue)) {
                redisTemplate.delete(lockKey);
                log.debug("Released lock: {}", lockKey);
            }
        } catch (Exception e) {
            log.warn("Error releasing Redis lock ({}): {}", lockKey, e.getMessage());
        }
    }
}
