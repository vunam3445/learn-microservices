package com.example.apigateway.application.service;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.function.Supplier;

@Slf4j
@Service
@RequiredArgsConstructor
public class CircuitBreakerService {

    private final CircuitBreakerRegistry circuitBreakerRegistry;

    public <T> T execute(String circuitBreakerName, Supplier<T> supplier, Supplier<T> fallback) {
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker(circuitBreakerName);
        Supplier<T> decoratedSupplier = CircuitBreaker.decorateSupplier(circuitBreaker, supplier);
        try {
            return decoratedSupplier.get();
        } catch (Throwable throwable) {
            log.warn("Circuit Breaker [{}] triggered fallback due to: {}", circuitBreakerName, throwable.getMessage());
            return fallback.get();
        }
    }
}
