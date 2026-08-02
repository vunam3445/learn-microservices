package com.example.inventoryservice.application.usecase.impl;

import com.example.inventoryservice.application.dto.CreateProductRequest;
import com.example.inventoryservice.application.dto.ProductResponse;
import com.example.inventoryservice.application.dto.UpdateProductRequest;
import com.example.inventoryservice.application.mapper.ProductMapper;
import com.example.inventoryservice.application.usecase.ProductUseCase;
import com.example.inventoryservice.domain.entity.Product;
import com.example.inventoryservice.domain.exception.ProductNotFoundException;
import com.example.inventoryservice.domain.repository.ProductRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductUseCaseImpl implements ProductUseCase {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public ProductResponse createProduct(CreateProductRequest createProductRequest) {
        Product product = Product.builder()
                .skuCode(createProductRequest.getSkuCode())
                .name(createProductRequest.getName())
                .description(createProductRequest.getDescription())
                .price(createProductRequest.getPrice())
                .totalStock(createProductRequest.getTotalStock())
                .build();
        Product savedProduct = productRepository.save(product);
        return productMapper.toResponse(savedProduct);
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, UpdateProductRequest request) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        existingProduct.setSkuCode(request.getSkuCode());
        existingProduct.setName(request.getName());
        existingProduct.setDescription(request.getDescription());
        existingProduct.setPrice(request.getPrice());
        if (request.getTotalStock() != null) {
            existingProduct.setTotalStock(request.getTotalStock());
        }

        Product updatedProduct = productRepository.save(existingProduct);
        return productMapper.toResponse(updatedProduct);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        productRepository.deleteById(product.getId());
    }
}

