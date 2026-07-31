package com.example.inventoryservice.application.usecase;

import com.example.inventoryservice.application.dto.CreateProductRequest;
import com.example.inventoryservice.application.dto.ProductResponse;
import com.example.inventoryservice.application.dto.UpdateProductRequest;

public interface ProductUseCase {
    ProductResponse createProduct(CreateProductRequest request);

    ProductResponse updateProduct(Long id, UpdateProductRequest request);

    void deleteProduct(Long id);
}

