package com.ecommerce.checkoutservice.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Extracts claims from JWT tokens in a stateless, microservice-friendly way
 * without requiring the shared signing secret.
 */
@Component
public class JwtParser {

    private static final Logger log = LoggerFactory.getLogger(JwtParser.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Long extractUserIdFromHeader(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }

        try {
            String token = authHeader.substring(7).trim();
            String[] parts = token.split("\\.");
            if (parts.length < 2) {
                return null;
            }

            byte[] decodedBytes = Base64.getUrlDecoder().decode(parts[1]);
            String payloadJson = new String(decodedBytes, StandardCharsets.UTF_8);

            JsonNode claims = objectMapper.readTree(payloadJson);

            if (claims.has("userId")) {
                return claims.get("userId").asLong();
            } else if (claims.has("id")) {
                return claims.get("id").asLong();
            } else if (claims.has("sub")) {
                try {
                    return Long.parseLong(claims.get("sub").asText());
                } catch (NumberFormatException ignored) {}
            }
        } catch (Exception e) {
            log.warn("Failed to parse JWT payload: {}", e.getMessage());
        }

        return null;
    }

    public String extractEmailFromHeader(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }

        try {
            String token = authHeader.substring(7).trim();
            String[] parts = token.split("\\.");
            if (parts.length < 2) {
                return null;
            }

            byte[] decodedBytes = Base64.getUrlDecoder().decode(parts[1]);
            String payloadJson = new String(decodedBytes, StandardCharsets.UTF_8);

            JsonNode claims = objectMapper.readTree(payloadJson);

            if (claims.has("email")) {
                return claims.get("email").asText();
            } else if (claims.has("sub") && claims.get("sub").asText().contains("@")) {
                return claims.get("sub").asText();
            }
        } catch (Exception e) {
            log.warn("Failed to parse email from JWT: {}", e.getMessage());
        }

        return null;
    }
}
