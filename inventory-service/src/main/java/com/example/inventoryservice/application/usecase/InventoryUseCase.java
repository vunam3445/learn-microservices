package com.example.inventoryservice.application.usecase;

import com.example.inventoryservice.application.dto.DeductStockRequest;
import com.example.inventoryservice.application.dto.InventoryCheckRequest;
import com.example.inventoryservice.application.dto.InventoryCheckRes;
import com.example.inventoryservice.application.dto.RestoreStockRequest;

public interface InventoryUseCase {

    InventoryCheckRes checkInventory(InventoryCheckRequest request);

    void deductStock(DeductStockRequest request);

    void restoreStock(RestoreStockRequest request);

}
