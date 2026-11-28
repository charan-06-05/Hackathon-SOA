package com.swiftdispatch.gateway.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Gateway JwtUtil Tests")
class JwtUtilTest {

    private JwtUtil jwtUtil;
    private final String testSecret = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";
    private SecretKey key;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", testSecret);
        key = Keys.hmacShaKeyFor(testSecret.getBytes(StandardCharsets.UTF_8));
    }

    private String createToken(String subject, String role, String userId, long expirationMs) {
        return Jwts.builder()
                .subject(subject)
                .claims(Map.of("role", role, "userId", userId))
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(key)
                .compact();
    }

    @Test
    @DisplayName("Validate token with valid signature and future expiration")
    void testValidateToken_Valid() {
        String token = createToken("user@example.com", "ROLE_CUSTOMER", "CUST-1001", 3600_000);
        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    @DisplayName("Validate token returns false when token is expired")
    void testValidateToken_Expired() {
        String expiredToken = createToken("user@example.com", "ROLE_CUSTOMER", "CUST-1001", -3600_000);
        assertFalse(jwtUtil.validateToken(expiredToken));
    }

    @Test
    @DisplayName("Validate token returns false for tampered signature")
    void testValidateToken_Tampered() {
        String validToken = createToken("user@example.com", "ROLE_CUSTOMER", "CUST-1001", 3600_000);
        String tamperedToken = validToken.substring(0, validToken.length() - 5) + "abcde";
        assertFalse(jwtUtil.validateToken(tamperedToken));
    }

    @Test
    @DisplayName("Validate token returns false for invalid strings")
    void testValidateToken_InvalidString() {
        assertFalse(jwtUtil.validateToken("not.a.valid.jwt"));
        assertFalse(jwtUtil.validateToken(""));
    }

    @Test
    @DisplayName("Extract email from valid JWT")
    void testExtractEmail() {
        String token = createToken("rajesh@example.com", "ROLE_CUSTOMER", "CUST-1001", 3600_000);
        assertEquals("rajesh@example.com", jwtUtil.extractEmail(token));
    }

    @Test
    @DisplayName("Extract role from valid JWT")
    void testExtractRole() {
        String token = createToken("admin@swiftdispatch.io", "ROLE_ADMIN", "ADM-001", 3600_000);
        assertEquals("ROLE_ADMIN", jwtUtil.extractRole(token));
    }

    @Test
    @DisplayName("Extract userId from valid JWT")
    void testExtractUserId() {
        String token = createToken("courier@swiftdispatch.io", "ROLE_COURIER", "CR-201", 3600_000);
        assertEquals("CR-201", jwtUtil.extractUserId(token));
    }
}
