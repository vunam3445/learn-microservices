package com.example.inventoryservice.presentation.controller;

import com.example.inventoryservice.application.dto.*;
import com.example.inventoryservice.application.usecase.InventoryUseCase;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @PostMapping("/check-batch")
    @RateLimiter(name = "inventoryRateLimiter", fallbackMethod = "batchRateLimitFallback")
    public ResponseEntity<List<InventoryCheckRes>> checkInventoryBatch(@Valid @RequestBody BatchInventoryCheckRequest request) {
        List<InventoryCheckRes> response = inventoryUseCase.checkInventoryBatch(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/deduct")
    public ResponseEntity<Void> deductStock(@Valid @RequestBody DeductStockRequest request) {
        inventoryUseCase.deductStock(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/deduct-batch")
    public ResponseEntity<Void> deductStockBatch(@Valid @RequestBody BatchDeductStockRequest request) {
        inventoryUseCase.deductStockBatch(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/restore")
    public ResponseEntity<Void> restoreStock(@Valid @RequestBody RestoreStockRequest request) {
        inventoryUseCase.restoreStock(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/restore-batch")
    public ResponseEntity<Void> restoreStockBatch(@Valid @RequestBody BatchRestoreStockRequest request) {
        inventoryUseCase.restoreStockBatch(request);
        return ResponseEntity.ok().build();
    }

    public ResponseEntity<InventoryCheckRes> rateLimitFallback(InventoryCheckRequest request, RequestNotPermitted ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
    }

    public ResponseEntity<List<InventoryCheckRes>> batchRateLimitFallback(BatchInventoryCheckRequest request, RequestNotPermitted ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
    }
}
