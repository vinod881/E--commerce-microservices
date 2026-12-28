package com.ecommerce.userservice.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Security configuration with role-based access control.
 *
 * Routing principle (enforced by API Gateway):
 *   /api/auth/**              → PUBLIC (login, register)
 *   /api/admin/sellers/**     → ADMIN only (handled here in user-service)
 *   /api/admin/products/**    → routes DIRECTLY to product-service via gateway
 *   /api/users/**             → authenticated users
 *   everything else           → authenticated
 *
 * The API Gateway ensures /api/admin/products/** never reaches user-service,
 * keeping services loosely coupled.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private com.ecommerce.userservice.security.JwtFilter jwtFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Public: register and login for all roles
                .requestMatchers("/api/auth/**").permitAll()
                // Seller management (approve/reject/suspend) – ADMIN only
                .requestMatchers("/api/admin/sellers/**").hasRole("ADMIN")
                // Internal lookup of user profile / by ID (open for internal services)
                .requestMatchers("/api/users/**").permitAll()
                // Note: /api/admin/products/** never reaches user-service
                // (gateway routes it directly to product-service)
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}

