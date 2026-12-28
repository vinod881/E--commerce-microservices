package com.ecommerce.cartservice.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Utility to extract claims (userId, email, role) directly from JWT token or authorization header.
 */
@Component
public class JwtParser {

    private static final Logger log = LoggerFactory.getLogger(JwtParser.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Long extractUserIdFromHeader(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }

        String token = authHeader.substring(7).trim();
        String[] parts = token.split("\\.");
        if (parts.length < 2) {
            return null;
        }

        try {
            byte[] decodedBytes = Base64.getUrlDecoder().decode(parts[1]);
            String payloadJson = new String(decodedBytes, StandardCharsets.UTF_8);
            JsonNode jsonNode = objectMapper.readTree(payloadJson);

            if (jsonNode.hasNonNull("userId")) {
                return jsonNode.get("userId").asLong();
            } else if (jsonNode.hasNonNull("id")) {
                return jsonNode.get("id").asLong();
            }
        } catch (Exception e) {
            log.warn("Could not decode JWT payload to extract userId: {}", e.getMessage());
        }

        return null;
    }

    public String extractRoleFromHeader(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }

        String token = authHeader.substring(7).trim();
        String[] parts = token.split("\\.");
        if (parts.length < 2) {
            return null;
        }

        try {
            byte[] decodedBytes = Base64.getUrlDecoder().decode(parts[1]);
            String payloadJson = new String(decodedBytes, StandardCharsets.UTF_8);
            JsonNode jsonNode = objectMapper.readTree(payloadJson);

            if (jsonNode.hasNonNull("role")) {
                return jsonNode.get("role").asText();
            }
        } catch (Exception e) {
            log.warn("Could not decode JWT payload to extract role: {}", e.getMessage());
        }

        return null;
    }
}
