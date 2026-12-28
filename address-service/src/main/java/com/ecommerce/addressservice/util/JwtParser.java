package com.ecommerce.addressservice.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Utility to extract claims (userId, role) directly from the JWT Bearer token.
 * Mirrors the implementation used in cart-service — no secret key needed since
 * the API Gateway has already verified the token's signature.
 */
@Component
public class JwtParser {

    private static final Logger log = LoggerFactory.getLogger(JwtParser.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Extract userId from the Authorization header.
     *
     * @param authHeader Value of the Authorization header (e.g. "Bearer eyJ...")
     * @return userId as Long, or null if extraction fails
     */
    public Long extractUserIdFromHeader(String authHeader) {
        String payload = decodePayload(authHeader);
        if (payload == null) return null;

        try {
            JsonNode jsonNode = objectMapper.readTree(payload);
            if (jsonNode.hasNonNull("userId")) {
                return jsonNode.get("userId").asLong();
            } else if (jsonNode.hasNonNull("id")) {
                return jsonNode.get("id").asLong();
            }
        } catch (Exception e) {
            log.warn("Could not parse userId from JWT payload: {}", e.getMessage());
        }
        return null;
    }

    /**
     * Extract role from the Authorization header.
     *
     * @param authHeader Value of the Authorization header
     * @return role string, or null if extraction fails
     */
    public String extractRoleFromHeader(String authHeader) {
        String payload = decodePayload(authHeader);
        if (payload == null) return null;

        try {
            JsonNode jsonNode = objectMapper.readTree(payload);
            if (jsonNode.hasNonNull("role")) {
                return jsonNode.get("role").asText();
            }
        } catch (Exception e) {
            log.warn("Could not parse role from JWT payload: {}", e.getMessage());
        }
        return null;
    }

    // ── Internal helpers ──────────────────────────────────────────────────────

    private String decodePayload(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        String token = authHeader.substring(7).trim();
        String[] parts = token.split("\\.");
        if (parts.length < 2) {
            return null;
        }
        try {
            byte[] decoded = Base64.getUrlDecoder().decode(parts[1]);
            return new String(decoded, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.warn("Could not Base64-decode JWT payload: {}", e.getMessage());
            return null;
        }
    }
}
