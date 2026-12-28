package com.ecommerce.apigateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.server.WebFilter;

/**
 * Global security headers filter applied to every response from the API Gateway.
 *
 * Headers added:
 *   X-Content-Type-Options     → prevents MIME-type sniffing
 *   X-Frame-Options            → prevents clickjacking (deny framing)
 *   X-XSS-Protection           → legacy XSS filter for older browsers
 *   Strict-Transport-Security  → enforce HTTPS (HSTS)
 *   Content-Security-Policy    → restrict resource loading
 *   Referrer-Policy            → controls referrer leakage
 *   Cache-Control              → prevent caching of sensitive API responses
 */
@Configuration
public class SecurityHeadersConfig {

    @Bean
    public WebFilter securityHeadersFilter() {
        return (exchange, chain) -> {
            exchange.getResponse().getHeaders().add("X-Content-Type-Options", "nosniff");
            exchange.getResponse().getHeaders().add("X-Frame-Options", "DENY");
            exchange.getResponse().getHeaders().add("X-XSS-Protection", "1; mode=block");
            exchange.getResponse().getHeaders().add(
                "Strict-Transport-Security", "max-age=31536000; includeSubDomains");
            exchange.getResponse().getHeaders().add(
                "Content-Security-Policy", "default-src 'self'");
            exchange.getResponse().getHeaders().add("Referrer-Policy", "strict-origin-when-cross-origin");
            exchange.getResponse().getHeaders().add(
                "Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
            return chain.filter(exchange);
        };
    }
}
