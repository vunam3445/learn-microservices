package com.example.inventoryservice.application.mapper;

import com.example.inventoryservice.application.dto.ProductResponse;
import com.example.inventoryservice.domain.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductResponse toResponse(Product product) {
        if (product == null) {
            return null;
        }

        return ProductResponse.builder()
                .id(product.getId())
                .skuCode(product.getSkuCode())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .totalStock(product.getTotalStock() != null ? product.getTotalStock() : 0)
                .build();
    }
}
