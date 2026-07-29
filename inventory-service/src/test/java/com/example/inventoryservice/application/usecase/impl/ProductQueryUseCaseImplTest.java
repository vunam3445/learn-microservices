package com.example.inventoryservice.application.usecase.impl;

import com.example.inventoryservice.application.dto.PagedResponse;
import com.example.inventoryservice.application.dto.ProductResponse;
import com.example.inventoryservice.application.mapper.ProductMapper;
import com.example.inventoryservice.domain.entity.Product;
import com.example.inventoryservice.domain.exception.ProductNotFoundException;
import com.example.inventoryservice.domain.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductQueryUseCaseImplTest {

    @Mock
    private ProductRepository productRepository;

    @Spy
    private ProductMapper productMapper = new ProductMapper();

    @InjectMocks
    private ProductQueryUseCaseImpl productQueryUseCase;

    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        sampleProduct = Product.builder()
                .id(1L)
                .skuCode("IPHONE15")
                .name("iPhone 15 Pro")
                .description("Flagship Smartphone")
                .price(new BigDecimal("999.99"))
                .totalStock(80)
                .build();
    }

    @Test
    void getProducts_ShouldReturnPagedResponse() {
        Page<Product> page = new PageImpl<>(List.of(sampleProduct));
        when(productRepository.findAll(any(Pageable.class))).thenReturn(page);

        PagedResponse<ProductResponse> result = productQueryUseCase.getProducts(0, 10, "id", "asc");

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("iPhone 15 Pro", result.getContent().get(0).getName());
        assertEquals(80, result.getContent().get(0).getTotalStock());
        assertEquals(1, result.getTotalElements());
        verify(productRepository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    void getProductById_WhenProductExists_ShouldReturnProductResponse() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

        ProductResponse result = productQueryUseCase.getProductById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("IPHONE15", result.getSkuCode());
        assertEquals(80, result.getTotalStock());
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void getProductById_WhenProductDoesNotExist_ShouldThrowProductNotFoundException() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productQueryUseCase.getProductById(999L));
        verify(productRepository, times(1)).findById(999L);
    }
}
