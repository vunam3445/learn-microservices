package com.example.apigateway.infrastructure.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import static org.junit.jupiter.api.Assertions.*;

class CorsConfigTest {

    @Test
    void testCorsConfigurationSource_WithWildcardOrigin() {
        CorsConfig corsConfig = new CorsConfig();
        ReflectionTestUtils.setField(corsConfig, "allowedOrigins", "*");
        ReflectionTestUtils.setField(corsConfig, "allowedMethods", "GET,POST,PUT,DELETE,OPTIONS,PATCH");
        ReflectionTestUtils.setField(corsConfig, "allowedHeaders", "Authorization,Content-Type,X-Requested-With,Accept");
        ReflectionTestUtils.setField(corsConfig, "maxAge", 3600L);

        CorsConfigurationSource source = corsConfig.corsConfigurationSource();
        MockHttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/api/v1/orders");
        request.addHeader("Origin", "http://localhost:3000");

        CorsConfiguration config = source.getCorsConfiguration(request);
        assertNotNull(config);
        assertNotNull(config.getAllowedOriginPatterns());
        assertTrue(config.getAllowedOriginPatterns().contains("*"));
        assertTrue(config.getAllowedMethods().contains("GET"));
        assertTrue(config.getAllowedMethods().contains("OPTIONS"));
        assertTrue(config.getAllowedHeaders().contains("Authorization"));
        assertEquals(3600L, config.getMaxAge());
        assertTrue(config.getAllowCredentials());
    }

    @Test
    void testCorsConfigurationSource_WithSpecificOrigins() {
        CorsConfig corsConfig = new CorsConfig();
        ReflectionTestUtils.setField(corsConfig, "allowedOrigins", "http://localhost:3000,https://app.example.com");
        ReflectionTestUtils.setField(corsConfig, "allowedMethods", "GET,POST");
        ReflectionTestUtils.setField(corsConfig, "allowedHeaders", "Authorization,Content-Type");
        ReflectionTestUtils.setField(corsConfig, "maxAge", 1800L);

        CorsConfigurationSource source = corsConfig.corsConfigurationSource();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/orders");

        CorsConfiguration config = source.getCorsConfiguration(request);
        assertNotNull(config);
        assertNotNull(config.getAllowedOrigins());
        assertTrue(config.getAllowedOrigins().contains("http://localhost:3000"));
        assertTrue(config.getAllowedOrigins().contains("https://app.example.com"));
        assertEquals(1800L, config.getMaxAge());
    }
}
