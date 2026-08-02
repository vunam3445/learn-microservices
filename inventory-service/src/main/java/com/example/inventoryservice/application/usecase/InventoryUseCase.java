package com.example.inventoryservice.application.usecase;

import com.example.inventoryservice.application.dto.*;

import java.util.List;

public interface InventoryUseCase {

    InventoryCheckRes checkInventory(InventoryCheckRequest request);

    List<InventoryCheckRes> checkInventoryBatch(BatchInventoryCheckRequest request);

    void deductStock(DeductStockRequest request);

    void deductStockBatch(BatchDeductStockRequest request);

    void restoreStock(RestoreStockRequest request);

    void restoreStockBatch(BatchRestoreStockRequest request);

}
