package com.example.orderservice.domain.exception;

public class ProductOutOfException extends RuntimeException {
    public ProductOutOfException(String message) {
        super(message);
    }
}
