package com.trinh.novelshop.service.impl;

import com.trinh.novelshop.dto.request.PaymentWebhookRequest;
import com.trinh.novelshop.exception.BadRequestException;
import com.trinh.novelshop.exception.ResourceNotFoundException;
import com.trinh.novelshop.model.order.Order;
import com.trinh.novelshop.model.order.OrderStatus;
import com.trinh.novelshop.model.order.OrderStatusHistory;
import com.trinh.novelshop.model.payment.Payment;
import com.trinh.novelshop.model.payment.PaymentStatus;
import com.trinh.novelshop.repository.OrderRepository;
import com.trinh.novelshop.repository.PaymentRepository;
import com.trinh.novelshop.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    @Override
    @Transactional
    public void handlePaymentWebhook(PaymentWebhookRequest request) {
        Payment payment = paymentRepository.findByOrderId(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "orderId", request.getOrderId()));

        // Verify amount matches
        if (payment.getAmount().compareTo(request.getAmount()) != 0) {
            throw new BadRequestException("Payment amount mismatch");
        }

        // Update payment
        payment.setTransactionId(request.getTransactionId());

        PaymentStatus paymentStatus;
        try {
            paymentStatus = PaymentStatus.valueOf(request.getStatus());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid payment status: " + request.getStatus());
        }
        payment.setStatus(paymentStatus);
        paymentRepository.save(payment);

        // If payment completed, confirm the order
        if (paymentStatus == PaymentStatus.COMPLETED) {
            Order order = payment.getOrder();
            OrderStatus oldStatus = order.getStatus();
            order.setStatus(OrderStatus.CONFIRMED);

            OrderStatusHistory statusHistory = OrderStatusHistory.builder()
                    .order(order)
                    .oldStatus(oldStatus)
                    .newStatus(OrderStatus.CONFIRMED)
                    .note("Payment confirmed via webhook")
                    .build();
            order.getStatusHistories().add(statusHistory);

            orderRepository.save(order);
        }
    }
}
