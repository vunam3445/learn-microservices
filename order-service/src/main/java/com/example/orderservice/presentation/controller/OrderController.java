package com.example.orderservice.presentation.controller;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    @GetMapping("/health")
    @RateLimiter(name = "orderRateLimiter", fallbackMethod = "rateLimitFallback")
    public ResponseEntity<String> checkHealth() {
        return ResponseEntity.ok("Order Service đang hoạt động tốt!");
    }

    public ResponseEntity<String> rateLimitFallback(RequestNotPermitted ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body("Hệ thống xử lý đơn hàng đang quá tải. Vui lòng thử lại sau!");
    }
}
