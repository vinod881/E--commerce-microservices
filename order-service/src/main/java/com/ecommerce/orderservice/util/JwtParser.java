package com.ecommerce.orderservice.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Utility to extract claims (like subject/email or userId) directly from a JWT Bearer token
 * without adding heavy cryptographic dependencies.
 */
@Component
public class JwtParser {

    private static final Logger log = LoggerFactory.getLogger(JwtParser.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Extracts the email (stored in 'sub' claim or 'email' claim) from an Authorization header.
     *
     * @param authHeader HTTP header value, typically "Bearer <token>"
     * @return email string if successfully parsed, or null if missing/invalid
     */
    public String extractEmailFromHeader(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }

        String token = authHeader.substring(7).trim();
        String[] parts = token.split("\\.");
        if (parts.length < 2) {
            return null;
        }

        try {
            // The payload is the 2nd segment, base64url encoded
            byte[] decodedBytes = Base64.getUrlDecoder().decode(parts[1]);
            String payloadJson = new String(decodedBytes, StandardCharsets.UTF_8);
            JsonNode jsonNode = objectMapper.readTree(payloadJson);

            // In user-service JwtUtil, subject is email (.subject(email))
            if (jsonNode.hasNonNull("sub")) {
                String sub = jsonNode.get("sub").asText();
                if (sub.contains("@")) {
                    return sub;
                }
            }

            if (jsonNode.hasNonNull("email")) {
                return jsonNode.get("email").asText();
            }

        } catch (Exception e) {
            log.warn("Could not decode JWT payload: {}", e.getMessage());
        }

        return null;
    }
}
