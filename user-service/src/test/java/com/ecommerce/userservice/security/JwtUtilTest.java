package com.ecommerce.userservice.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("JwtUtil — Unit Tests")
class JwtUtilTest {

    private JwtUtil jwtUtil;

    private static final String SECRET =
            "my_super_secret_key_which_must_be_at_least_32_bytes_long_for_security_reasons";

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", SECRET);
    }

    @Test
    @DisplayName("Generate token — contains correct claims")
    void generateToken_containsCorrectClaims() {
        String token = jwtUtil.generateToken("test@example.com", "CUSTOMER", 1L, "APPROVED");

        assertThat(token).isNotBlank();
        assertThat(jwtUtil.extractEmail(token)).isEqualTo("test@example.com");
        assertThat(jwtUtil.extractRole(token)).isEqualTo("CUSTOMER");
        assertThat(jwtUtil.extractUserId(token)).isEqualTo(1L);
        assertThat(jwtUtil.extractStatus(token)).isEqualTo("APPROVED");
    }

    @Test
    @DisplayName("Validate token — valid token returns true")
    void validateToken_validToken_returnsTrue() {
        String token = jwtUtil.generateToken("seller@example.com", "SELLER", 5L, "APPROVED");
        assertThat(jwtUtil.validateToken(token)).isTrue();
    }

    @Test
    @DisplayName("Validate token — tampered token returns false")
    void validateToken_tamperedToken_returnsFalse() {
        String token = jwtUtil.generateToken("admin@example.com", "ADMIN", 1L, "APPROVED");
        String tampered = token.substring(0, token.length() - 5) + "XXXXX";
        assertThat(jwtUtil.validateToken(tampered)).isFalse();
    }

    @Test
    @DisplayName("Validate token — empty string returns false")
    void validateToken_emptyString_returnsFalse() {
        assertThat(jwtUtil.validateToken("")).isFalse();
    }

    @Test
    @DisplayName("Generate token — different roles produce different tokens")
    void generateToken_differentRoles_producesDifferentTokens() {
        String customerToken = jwtUtil.generateToken("same@example.com", "CUSTOMER", 1L, "APPROVED");
        String adminToken    = jwtUtil.generateToken("same@example.com", "ADMIN",    1L, "APPROVED");
        assertThat(customerToken).isNotEqualTo(adminToken);
    }
}
