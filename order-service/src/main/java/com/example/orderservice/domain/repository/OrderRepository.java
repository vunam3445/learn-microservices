package com.example.orderservice.domain.repository;

import com.example.orderservice.domain.entity.Order;
import java.util.Optional;

public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findByOrderNumber(String orderNumber);
}
