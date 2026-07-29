package com.example.inventoryservice.presentation.controller;

import com.example.inventoryservice.application.dto.PagedResponse;
import com.example.inventoryservice.application.dto.ProductResponse;
import com.example.inventoryservice.application.usecase.ProductQueryUseCase;
import com.example.inventoryservice.domain.exception.ProductNotFoundException;
import com.example.inventoryservice.infrastructure.web.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ProductQueryUseCase productQueryUseCase;

    @InjectMocks
    private ProductController productController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(productController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getProducts_ShouldReturnPagedResponse() throws Exception {
        ProductResponse sampleResponse = ProductResponse.builder()
                .id(1L)
                .skuCode("SKU123")
                .name("Test Product")
                .description("Test Description")
                .price(new BigDecimal("100.00"))
                .totalStock(20)
                .build();

        PagedResponse<ProductResponse> pagedResponse = PagedResponse.<ProductResponse>builder()
                .content(List.of(sampleResponse))
                .page(0)
                .size(10)
                .totalElements(1)
                .totalPages(1)
                .last(true)
                .build();

        when(productQueryUseCase.getProducts(anyInt(), anyInt(), anyString(), anyString())).thenReturn(pagedResponse);

        mockMvc.perform(get("/api/v1/products")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].skuCode").value("SKU123"))
                .andExpect(jsonPath("$.content[0].name").value("Test Product"))
                .andExpect(jsonPath("$.content[0].totalStock").value(20))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getProductById_WhenExists_ShouldReturnProduct() throws Exception {
        ProductResponse sampleResponse = ProductResponse.builder()
                .id(1L)
                .skuCode("SKU123")
                .name("Test Product")
                .description("Test Description")
                .price(new BigDecimal("100.00"))
                .totalStock(20)
                .build();

        when(productQueryUseCase.getProductById(1L)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/v1/products/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test Product"))
                .andExpect(jsonPath("$.totalStock").value(20));
    }

    @Test
    void getProductById_WhenNotFound_ShouldReturn404() throws Exception {
        when(productQueryUseCase.getProductById(999L)).thenThrow(new ProductNotFoundException(999L));

        mockMvc.perform(get("/api/v1/products/999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Product not found with id: 999"));
    }
}
