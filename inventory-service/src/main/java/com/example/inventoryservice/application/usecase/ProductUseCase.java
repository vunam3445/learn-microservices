package com.example.inventoryservice.application.usecase;

import com.example.inventoryservice.application.dto.CreateProductRequest;
import com.example.inventoryservice.application.dto.ProductResponse;

public interface ProductUseCase {
    ProductResponse createProduct(CreateProductRequest request);

    ProductResponse updateProduct(Long id, CreateProductRequest request);

    void deleteProduct(Long id);
}

