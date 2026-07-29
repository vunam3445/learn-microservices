package com.example.inventoryservice.infrastructure.persistence.jpa;

import com.example.inventoryservice.domain.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataProductRepository extends JpaRepository<Product, Long> {
}
