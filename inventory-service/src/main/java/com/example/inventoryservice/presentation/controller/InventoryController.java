package com.example.inventoryservice.presentation.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    @GetMapping("/check")
    public ResponseEntity<String> checkInventory(@RequestParam String productId) {
        return ResponseEntity.ok("Sản phẩm ID " + productId + " hiện còn hàng trong kho!");
    }
}
