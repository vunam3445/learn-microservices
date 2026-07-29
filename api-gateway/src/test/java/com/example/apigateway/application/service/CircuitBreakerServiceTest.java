package com.example.apigateway.application.service;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CircuitBreakerServiceTest {

    private CircuitBreakerService circuitBreakerService;

    @BeforeEach
    void setUp() {
        CircuitBreakerRegistry registry = CircuitBreakerRegistry.ofDefaults();
        circuitBreakerService = new CircuitBreakerService(registry);
    }

    @Test
    @DisplayName("Should return normal result when supplier succeeds")
    void execute_Success() {
        String result = circuitBreakerService.execute(
                "testCB",
                () -> "Success Response",
                () -> "Fallback Response"
        );

        assertEquals("Success Response", result);
    }

    @Test
    @DisplayName("Should return fallback result when supplier throws exception")
    void execute_FallbackOnException() {
        String result = circuitBreakerService.execute(
                "testCB",
                () -> {
                    throw new RuntimeException("Downstream timeout");
                },
                () -> "Fallback Response"
        );

        assertEquals("Fallback Response", result);
    }
}
