package com.example.inventoryservice.application.usecase.impl;

import com.example.inventoryservice.application.dto.DeductStockRequest;
import com.example.inventoryservice.application.dto.InventoryCheckRequest;
import com.example.inventoryservice.application.dto.InventoryCheckRes;
import com.example.inventoryservice.application.dto.RestoreStockRequest;
import com.example.inventoryservice.application.usecase.InventoryUseCase;
import com.example.inventoryservice.domain.entity.Product;
import com.example.inventoryservice.domain.exception.ProductNotFoundException;
import com.example.inventoryservice.domain.exception.ProductOutOfStockException;
import com.example.inventoryservice.domain.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InventoryUseCaseImpl implements InventoryUseCase {

    private final ProductRepository productRepository;

    @Override
    @Transactional(readOnly = true)
    public InventoryCheckRes checkInventory(InventoryCheckRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ProductNotFoundException(request.getProductId()));

        if (product.getTotalStock() < request.getQuantity()) {
            throw new ProductOutOfStockException(product.getId());
        }

        return InventoryCheckRes.builder()
                .productId(product.getId())
                .availableStock(product.getTotalStock())
                .inStock(true)
                .build();
    }

    @Override
    @Transactional
    public void deductStock(DeductStockRequest request) {
        // Sử dụng Pessimistic Lock (SELECT FOR UPDATE) để khóa dòng dữ liệu chống Race Condition
        Product product = productRepository.findByIdWithLock(request.getProductId())
                .orElseThrow(() -> new ProductNotFoundException(request.getProductId()));

        if (product.getTotalStock() < request.getQuantity()) {
            throw new ProductOutOfStockException(product.getId());
        }

        product.setTotalStock(product.getTotalStock() - request.getQuantity());
        productRepository.save(product);
    }

    @Override
    @Transactional
    public void restoreStock(RestoreStockRequest request) {
        // Sử dụng Pessimistic Lock để khóa dòng dữ liệu khi hoàn kho
        Product product = productRepository.findByIdWithLock(request.getProductId())
                .orElseThrow(() -> new ProductNotFoundException(request.getProductId()));

        product.setTotalStock(product.getTotalStock() + request.getQuantity());
        productRepository.save(product);
    }
}
