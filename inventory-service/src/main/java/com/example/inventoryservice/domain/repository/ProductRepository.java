package com.example.inventoryservice.domain.repository;

import com.example.inventoryservice.domain.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface ProductRepository {
    Page<Product> findAll(Pageable pageable);

    Optional<Product> findById(Long id);

    Optional<Product> findByIdWithLock(Long id);

    Product save(Product product);

    void deleteById(Long id);

}
