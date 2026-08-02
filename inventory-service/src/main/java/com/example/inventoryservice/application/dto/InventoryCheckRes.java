package com.example.inventoryservice.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryCheckRes {
    private Long productId;
    private boolean inStock;

    private Integer availableStock;

}
