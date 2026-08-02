package com.example.orderservice.application.usecase;

import com.example.orderservice.application.dto.CreateOrderRequest;
import com.example.orderservice.application.dto.OrderResponse;

public interface OrderBusiness {
    OrderResponse createOrder(CreateOrderRequest request);
}
