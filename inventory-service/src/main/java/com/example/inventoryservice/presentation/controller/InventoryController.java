package com.example.inventoryservice.presentation.controller;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    @GetMapping("/check")
    @RateLimiter(name = "inventoryRateLimiter", fallbackMethod = "rateLimitFallback")
    public ResponseEntity<String> checkInventory(@RequestParam String productId) {
        return ResponseEntity.ok("Sản phẩm ID " + productId + " hiện còn hàng trong kho!");
    }

    public ResponseEntity<String> rateLimitFallback(String productId, RequestNotPermitted ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body("Hệ thống kiểm tra tồn kho đang quá tải. Vui lòng thử lại sau!");
    }
}
