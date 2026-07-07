package com.trinh.novelshop.service;

import com.trinh.novelshop.dto.request.CheckoutRequest;
import com.trinh.novelshop.dto.request.UpdateOrderStatusRequest;
import com.trinh.novelshop.dto.response.OrderDetailResponse;
import com.trinh.novelshop.dto.response.OrderResponse;

import java.util.List;
import java.util.UUID;

public interface OrderService {

    OrderResponse checkout(Long userId, CheckoutRequest request);

    List<OrderResponse> getMyOrders(Long userId);

    OrderDetailResponse getOrderById(UUID orderId, Long userId);

    void updateOrderStatus(UUID orderId, UpdateOrderStatusRequest request);
}
