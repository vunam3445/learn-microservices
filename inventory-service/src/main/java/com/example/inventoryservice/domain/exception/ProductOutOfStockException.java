package com.example.inventoryservice.domain.exception;

public class ProductOutOfStockException extends RuntimeException {
    public ProductOutOfStockException(Long id) {
        super("Product out of with id: " + id);
    }
}
