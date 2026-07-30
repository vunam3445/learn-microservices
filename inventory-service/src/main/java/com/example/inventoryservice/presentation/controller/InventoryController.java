package com.example.inventoryservice.presentation.controller;

import com.example.inventoryservice.application.dto.DeductStockRequest;
import com.example.inventoryservice.application.dto.InventoryCheckRequest;
import com.example.inventoryservice.application.dto.InventoryCheckRes;
import com.example.inventoryservice.application.dto.RestoreStockRequest;
import com.example.inventoryservice.application.usecase.InventoryUseCase;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryUseCase inventoryUseCase;

    @PostMapping("/check")
    @RateLimiter(name = "inventoryRateLimiter", fallbackMethod = "rateLimitFallback")
    public ResponseEntity<InventoryCheckRes> checkInventory(@Valid @RequestBody InventoryCheckRequest request) {
        InventoryCheckRes response = inventoryUseCase.checkInventory(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/deduct")
    public ResponseEntity<Void> deductStock(@Valid @RequestBody DeductStockRequest request) {
        inventoryUseCase.deductStock(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/restore")
    public ResponseEntity<Void> restoreStock(@Valid @RequestBody RestoreStockRequest request) {
        inventoryUseCase.restoreStock(request);
        return ResponseEntity.ok().build();
    }

    public ResponseEntity<InventoryCheckRes> rateLimitFallback(InventoryCheckRequest request, RequestNotPermitted ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
    }
}
