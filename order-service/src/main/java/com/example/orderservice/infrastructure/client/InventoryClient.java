package com.example.orderservice.infrastructure.client;

import com.example.orderservice.infrastructure.client.dto.BatchDeductStockRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "inventory-service", url = "${application.config.inventory-url:http://localhost:8082}")
public interface InventoryClient {

    @PostMapping("/api/v1/inventory/deduct-batch")
    ResponseEntity<Void> deductStockBatch(@RequestBody BatchDeductStockRequest request);
}
