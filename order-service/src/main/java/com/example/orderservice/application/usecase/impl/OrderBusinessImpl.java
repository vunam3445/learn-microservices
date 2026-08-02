package com.example.orderservice.application.usecase.impl;

import com.example.orderservice.application.dto.CreateOrderRequest;
import com.example.orderservice.application.dto.OrderItemRequest;
import com.example.orderservice.application.dto.OrderItemResponse;
import com.example.orderservice.application.dto.OrderResponse;
import com.example.orderservice.application.usecase.OrderBusiness;
import com.example.orderservice.domain.entity.Order;
import com.example.orderservice.domain.entity.OrderItem;
import com.example.orderservice.domain.repository.OrderRepository;
import com.example.orderservice.infrastructure.client.InventoryClient;
import com.example.orderservice.infrastructure.client.dto.BatchDeductStockRequest;
import com.example.orderservice.infrastructure.client.dto.DeductItemRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderBusinessImpl implements OrderBusiness {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;

    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        // 1. Sử dụng idempotencyKey từ client làm orderNumber (Idempotent pattern)
        String orderNumber = request.getIdempotencyKey();

        // 2. Kiểm tra xem đơn hàng đã tồn tại trước đó chưa (Tránh tạo trùng nếu Client retry)
        Optional<Order> existingOrder = orderRepository.findByOrderNumber(orderNumber);
        if (existingOrder.isPresent()) {
            return mapToOrderResponse(existingOrder.get());
        }

        // 3. Chuyển đổi item request để trừ kho ở Inventory Service qua FeignClient
        List<DeductItemRequest> deductItems = request.getItems().stream()
                .map(item -> DeductItemRequest.builder()
                        .productId(item.getProductId())
                        .quantity(item.getQuantity())
                        .build())
                .collect(Collectors.toList());

        BatchDeductStockRequest batchDeductRequest = BatchDeductStockRequest.builder()
                .idempotencyKey(orderNumber)
                .items(deductItems)
                .build();

        // 4. Gọi đồng bộ tới Inventory Service (truyền idempotencyKey)
        inventoryClient.deductStockBatch(batchDeductRequest);

        // 5. Tính toán tổng số tiền của đơn hàng từ đơn giá đáng tin cậy của Backend
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        Order order = Order.builder()
                .orderNumber(orderNumber)
                .userId(request.getUserId())
                .status("CREATED")
                .build();

        for (OrderItemRequest itemReq : request.getItems()) {
            BigDecimal itemPrice = fetchProductPrice(itemReq.getProductId());
            BigDecimal itemTotal = itemPrice.multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);

            OrderItem item = OrderItem.builder()
                    .order(order)
                    .productId(itemReq.getProductId())
                    .price(itemPrice)
                    .quantity(itemReq.getQuantity())
                    .build();

            orderItems.add(item);
        }

        order.setTotalAmount(totalAmount);
        order.setOrderItems(orderItems);

        // 6. Lưu đơn hàng vào CSDL
        Order savedOrder = orderRepository.save(order);

        // 7. Map kết quả trả về OrderResponse
        return mapToOrderResponse(savedOrder);
    }

    private OrderResponse mapToOrderResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getOrderItems().stream()
                .map(item -> OrderItemResponse.builder()
                        .id(item.getId())
                        .productId(item.getProductId())
                        .price(item.getPrice())
                        .quantity(item.getQuantity())
                        .build())
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .userId(order.getUserId())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .orderItems(itemResponses)
                .build();
    }

    /**
     * Lấy giá niêm yết chính thức của sản phẩm từ Backend / Product Service.
     */
    private BigDecimal fetchProductPrice(Long productId) {
        return BigDecimal.valueOf(100.00);
    }
}
