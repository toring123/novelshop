package com.trinh.novelshop.controller;

import com.trinh.novelshop.dto.request.CheckoutRequest;
import com.trinh.novelshop.dto.request.UpdateOrderStatusRequest;
import com.trinh.novelshop.dto.response.MessageResponse;
import com.trinh.novelshop.dto.response.OrderDetailResponse;
import com.trinh.novelshop.dto.response.OrderResponse;
import com.trinh.novelshop.security.CustomUserDetails;
import com.trinh.novelshop.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * POST /api/v1/orders/checkout
     * Place a new order (checkout).
     */
    @PostMapping("/orders/checkout")
    public ResponseEntity<OrderResponse> checkout(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CheckoutRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.checkout(userDetails.getId(), request));
    }

    /**
     * GET /api/v1/orders
     * List all orders for the authenticated user.
     */
    @GetMapping("/orders")
    public ResponseEntity<List<OrderResponse>> getMyOrders(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(orderService.getMyOrders(userDetails.getId()));
    }

    /**
     * GET /api/v1/orders/{id}
     * Get full details of a specific order.
     */
    @GetMapping("/orders/{id}")
    public ResponseEntity<OrderDetailResponse> getOrderById(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID id) {
        return ResponseEntity.ok(orderService.getOrderById(id, userDetails.getId()));
    }

    /**
     * PUT /api/v1/admin/orders/{id}/status
     * [ADMIN] Update the status of an order.
     */
    @PutMapping("/admin/orders/{id}/status")
    public ResponseEntity<MessageResponse> updateOrderStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateOrderStatusRequest request
    ) {
        orderService.updateOrderStatus(id, request);
        return ResponseEntity.ok(MessageResponse.builder()
                .message("Order status updated successfully")
                .build());
    }
}
