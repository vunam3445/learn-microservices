package com.example.inventoryservice.application.usecase;

import com.example.inventoryservice.application.dto.DeductStockRequest;
import com.example.inventoryservice.application.service.IdempotencyService;
import com.example.inventoryservice.domain.entity.Product;
import com.example.inventoryservice.domain.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@SpringBootTest
public class InventoryUseCaseConcurrencyTest {

    @Autowired
    private InventoryUseCase inventoryUseCase;

    @Autowired
    private ProductRepository productRepository;

    @MockitoBean
    private IdempotencyService idempotencyService;

    private final Long productId = 2L;

    @BeforeEach
    void setUp() {
        when(idempotencyService.tryProcess(anyString())).thenReturn(true);

        // Đảm bảo sản phẩm ID = 2 tồn tại trong DB với tồn kho ban đầu = 200
        Product product = productRepository.findById(productId).orElseGet(() -> 
            Product.builder()
                .id(productId)
                .skuCode("PRODUCT-002")
                .name("Sản phẩm mẫu 002")
                .price(BigDecimal.valueOf(500000))
                .totalStock(200)
                .build()
        );
        
        // Đặt lại tồn kho đúng bằng 200 trước mỗi lần test
        product.setTotalStock(200);
        productRepository.save(product);
    }

    @Test
    @DisplayName("Test 250 threads đồng thời trừ kho của Product ID = 2 (tồn kho ban đầu 200)")
    void testConcurrentDeductStock_ProductId2() throws InterruptedException {
        int initialStock = 200;
        int numberOfThreads = 250; // 250 luồng đồng thời tranh chấp mua hàng
        int quantityPerDeduct = 1;

        ExecutorService executorService = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch latch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(numberOfThreads);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        for (int i = 0; i < numberOfThreads; i++) {
            executorService.submit(() -> {
                try {
                    latch.await(); // 250 luồng đứng chờ ở vạch xuất phát
                    inventoryUseCase.deductStock(new DeductStockRequest(UUID.randomUUID().toString(), productId, quantityPerDeduct));
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    failCount.incrementAndGet();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        System.out.println(">>> Bắt đầu bắn 250 requests trừ kho đồng thời cho Product ID = 2...");
        latch.countDown(); // Cho phép 250 luồng chạy cùng 1 mili giây!
        doneLatch.await(); // Đợi toàn bộ 250 luồng hoàn thành

        Product finalProduct = productRepository.findById(productId).orElseThrow();

        System.out.println("\n=== KẾT QUẢ TEST CONCURRENCY (PRODUCT ID = 2) ===");
        System.out.println("Tồn kho ban đầu        : " + initialStock);
        System.out.println("Tổng số luồng tranh chấp: " + numberOfThreads);
        System.out.println("Trừ kho thành công     : " + successCount.get() + " đơn");
        System.out.println("Trừ kho thất bại (hết) : " + failCount.get() + " đơn");
        System.out.println("Tồn kho còn lại trong DB: " + finalProduct.getTotalStock());
        System.out.println("=================================================\n");

        // Kiểm tra tính chính xác:
        // Đặt kho 200 -> 250 người mua -> Chỉ 200 người thành công, 50 người thất bại
        assertEquals(200, successCount.get(), "Số đơn thành công phải đúng bằng 200");
        assertEquals(50, failCount.get(), "Số đơn thất bại phải đúng bằng 50");
        assertEquals(0, finalProduct.getTotalStock(), "Tồn kho trong DB phải bằng 0 (không âm)");
    }
}
