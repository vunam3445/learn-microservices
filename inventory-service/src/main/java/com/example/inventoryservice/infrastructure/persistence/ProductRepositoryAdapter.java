package com.example.inventoryservice.infrastructure.persistence;

import com.example.inventoryservice.domain.entity.Product;
import com.example.inventoryservice.domain.repository.ProductRepository;
import com.example.inventoryservice.infrastructure.persistence.jpa.SpringDataProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ProductRepositoryAdapter implements ProductRepository {

    private final SpringDataProductRepository springDataProductRepository;

    @Override
    public Page<Product> findAll(Pageable pageable) {
        return springDataProductRepository.findAll(pageable);
    }

    @Override
    public Optional<Product> findById(Long id) {
        return springDataProductRepository.findById(id);
    }

    @Override
    public Optional<Product> findByIdWithLock(Long id) {
        return springDataProductRepository.findByIdWithLock(id);
    }

    @Override
    public java.util.List<Product> findAllByIds(java.util.List<Long> ids) {
        return springDataProductRepository.findAllByIdIn(ids);
    }

    @Override
    public java.util.List<Product> findAllByIdsWithLock(java.util.List<Long> ids) {
        return springDataProductRepository.findAllByIdsWithLock(ids);
    }

    @Override
    public Product save(Product product) {
        return springDataProductRepository.save(product);
    }

    @Override
    public void deleteById(Long id) {
        springDataProductRepository.deleteById(id);
    }

}
