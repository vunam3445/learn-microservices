package com.example.inventoryservice.application.usecase;

import com.example.inventoryservice.application.dto.PagedResponse;
import com.example.inventoryservice.application.dto.ProductResponse;

public interface ProductQueryUseCase {
    PagedResponse<ProductResponse> getProducts(int page, int size, String sortBy, String sortDir);

    ProductResponse getProductById(Long id);

}
