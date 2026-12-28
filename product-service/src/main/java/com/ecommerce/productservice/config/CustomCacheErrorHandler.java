package com.ecommerce.productservice.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Configuration;

/**
 * Ensures graceful degradation: if Redis goes down, cache errors
 * are caught, logged, and treated as a cache miss, allowing the application
 * to fall back directly to MySQL without failing user requests.
 */
@Configuration
public class CustomCacheErrorHandler implements CacheErrorHandler {

    private static final Logger log = LoggerFactory.getLogger(CustomCacheErrorHandler.class);

    @Override
    public void handleCacheGetError(RuntimeException exception, Cache cache, Object key) {
        log.warn("Redis unreachable on GET for cache '{}', key '{}'. Falling back to database: {}",
                cache.getName(), key, exception.getMessage());
    }

    @Override
    public void handleCachePutError(RuntimeException exception, Cache cache, Object key, Object value) {
        log.warn("Redis unreachable on PUT for cache '{}', key '{}'. Skipping cache write: {}",
                cache.getName(), key, exception.getMessage());
    }

    @Override
    public void handleCacheEvictError(RuntimeException exception, Cache cache, Object key) {
        log.warn("Redis unreachable on EVICT for cache '{}', key '{}'. Skipping cache evict: {}",
                cache.getName(), key, exception.getMessage());
    }

    @Override
    public void handleCacheClearError(RuntimeException exception, Cache cache) {
        log.warn("Redis unreachable on CLEAR for cache '{}'. Skipping cache clear: {}",
                cache.getName(), exception.getMessage());
    }
}
