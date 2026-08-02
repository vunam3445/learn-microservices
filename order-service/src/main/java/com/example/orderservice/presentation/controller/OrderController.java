package com.example.orderservice.presentation.controller;

import com.example.orderservice.application.dto.CreateOrderRequest;
import com.example.orderservice.application.dto.OrderResponse;
import com.example.orderservice.application.usecase.OrderBusiness;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderBusiness orderBusiness;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        OrderResponse response = orderBusiness.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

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
