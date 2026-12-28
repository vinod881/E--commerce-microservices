package com.ecommerce.apigateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

import java.net.InetSocketAddress;

/**
 * Rate Limiter Key Resolver configuration.
 *
 * Uses the client's remote IP address as the rate-limiting key.
 * This works correctly behind a reverse proxy when X-Forwarded-For is set.
 *
 * Future upgrade: switch to JWT user ID for per-user rate limiting
 * once authentication headers are propagated through the gateway.
 */
@Configuration
public class RateLimiterConfig {

    /**
     * IP-based key resolver.
     * Falls back to "unknown" when the remote address is unavailable
     * (e.g., during unit tests or when behind a misconfigured proxy).
     */
    @Bean
    public KeyResolver ipKeyResolver() {
        return exchange -> {
            InetSocketAddress remoteAddress = exchange.getRequest().getRemoteAddress();
            String ip = (remoteAddress != null)
                    ? remoteAddress.getAddress().getHostAddress()
                    : "unknown";
            return Mono.just(ip);
        };
    }
}
