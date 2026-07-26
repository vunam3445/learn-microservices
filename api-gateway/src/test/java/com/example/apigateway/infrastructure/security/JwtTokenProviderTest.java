package com.example.apigateway.infrastructure.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        // 256-bit secret key in base64
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970");
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationInMs", 3600000L);
    }

    @Test
    void generateToken_And_ValidateToken_Success() {
        String token = jwtTokenProvider.generateToken(1L, "vunam", List.of("ROLE_USER"));
        assertNotNull(token);
        assertTrue(jwtTokenProvider.validateToken(token));
    }

    @Test
    void getUserIdFromToken_Success() {
        String token = jwtTokenProvider.generateToken(100L, "testuser", List.of("ROLE_USER"));
        Long userId = jwtTokenProvider.getUserIdFromToken(token);
        assertEquals(100L, userId);
    }

    @Test
    void getUsernameFromToken_Success() {
        String token = jwtTokenProvider.generateToken(100L, "testuser", List.of("ROLE_USER"));
        String username = jwtTokenProvider.getUsernameFromToken(token);
        assertEquals("testuser", username);
    }

    @Test
    void getRolesFromToken_Success() {
        String token = jwtTokenProvider.generateToken(100L, "testuser", List.of("ROLE_USER", "ROLE_ADMIN"));
        Set<String> roles = jwtTokenProvider.getRolesFromToken(token);
        assertTrue(roles.contains("ROLE_USER"));
        assertTrue(roles.contains("ROLE_ADMIN"));
    }

    @Test
    void validateToken_InvalidToken_ReturnsFalse() {
        assertFalse(jwtTokenProvider.validateToken("invalid.token.str"));
    }
}
