package com.swiftdispatch.auth.service;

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

@DisplayName("Auth Service JwtService Unit Tests")
class JwtServiceTest {

    private JwtService jwtService;
    private final String testSecret = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";
    private final long testExpirationMs = 3600_000;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret", testSecret);
        ReflectionTestUtils.setField(jwtService, "expirationMs", testExpirationMs);
    }

    @Test
    @DisplayName("Generate token and verify subject, claims and validity")
    void testGenerateToken_Valid() {
        String token = jwtService.generateToken("test@example.com", "CUSTOMER", "CUST-1001", "Test Customer");

        assertNotNull(token);
        assertTrue(jwtService.isTokenValid(token));
        assertEquals("test@example.com", jwtService.extractEmail(token));
        assertEquals("ROLE_CUSTOMER", jwtService.extractRole(token));
        assertEquals("CUST-1001", jwtService.extractUserId(token));
    }

    @Test
    @DisplayName("Validate token returns false for expired token")
    void testIsTokenValid_ExpiredToken() {
        SecretKey key = Keys.hmacShaKeyFor(testSecret.getBytes(StandardCharsets.UTF_8));
        String expiredToken = Jwts.builder()
                .subject("expired@example.com")
                .claims(Map.of("role", "ROLE_CUSTOMER", "userId", "CUST-000"))
                .issuedAt(new Date(System.currentTimeMillis() - 7200_000))
                .expiration(new Date(System.currentTimeMillis() - 3600_000))
                .signWith(key)
                .compact();

        assertFalse(jwtService.isTokenValid(expiredToken));
    }

    @Test
    @DisplayName("Validate token returns false for tampered signature")
    void testIsTokenValid_TamperedToken() {
        String token = jwtService.generateToken("user@example.com", "CUSTOMER", "CUST-1001", "User");
        String tampered = token.substring(0, token.length() - 6) + "tamper";

        assertFalse(jwtService.isTokenValid(tampered));
    }

    @Test
    @DisplayName("Validate token returns false for malformed token string")
    void testIsTokenValid_MalformedToken() {
        assertFalse(jwtService.isTokenValid("not-a-valid-token"));
        assertFalse(jwtService.isTokenValid(""));
    }
}
