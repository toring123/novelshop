package com.trinh.novelshop.service.impl;

import com.trinh.novelshop.dto.request.CheckoutRequest;
import com.trinh.novelshop.dto.request.OrderItemRequest;
import com.trinh.novelshop.dto.request.UpdateOrderStatusRequest;
import com.trinh.novelshop.dto.response.OrderDetailResponse;
import com.trinh.novelshop.dto.response.OrderResponse;
import com.trinh.novelshop.exception.BadRequestException;
import com.trinh.novelshop.exception.ResourceNotFoundException;
import com.trinh.novelshop.mapper.OrderMapper;
import com.trinh.novelshop.model.catalog.Book;
import com.trinh.novelshop.model.order.Order;
import com.trinh.novelshop.model.order.OrderItem;
import com.trinh.novelshop.model.order.OrderStatus;
import com.trinh.novelshop.model.order.OrderStatusHistory;
import com.trinh.novelshop.model.payment.Payment;
import com.trinh.novelshop.model.payment.PaymentMethod;
import com.trinh.novelshop.model.payment.PaymentStatus;
import com.trinh.novelshop.model.security.User;
import com.trinh.novelshop.repository.BookRepository;
import com.trinh.novelshop.repository.OrderRepository;
import com.trinh.novelshop.repository.PaymentRepository;
import com.trinh.novelshop.repository.UserRepository;
import com.trinh.novelshop.service.OrderService;
import com.trinh.novelshop.service.VoucherService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;
    private final VoucherService voucherService;
    private final OrderMapper orderMapper;

    @Override
    @Transactional
    public OrderResponse checkout(Long userId, CheckoutRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // 1. Build order
        Order order = Order.builder()
                .user(user)
                .shippingAddress(request.getShippingAddress())
                .status(OrderStatus.PENDING)
                .build();

        // 2. Process each item: validate stock, calculate prices
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequest itemReq : request.getItems()) {
            Book book = bookRepository.findById(itemReq.getBookId())
                    .filter(b -> !b.getIsDeleted())
                    .orElseThrow(() -> new ResourceNotFoundException("Book", "id", itemReq.getBookId()));

            if (book.getStockQuantity() < itemReq.getQuantity()) {
                throw new BadRequestException(
                        String.format("Insufficient stock for '%s'. Available: %d, Requested: %d",
                                book.getTitle(), book.getStockQuantity(), itemReq.getQuantity()));
            }

            // Decrement stock
            book.setStockQuantity(book.getStockQuantity() - itemReq.getQuantity());
            bookRepository.save(book);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .book(book)
                    .quantity(itemReq.getQuantity())
                    .unitPrice(book.getPrice())
                    .build();
            order.getOrderItems().add(orderItem);

            totalAmount = totalAmount.add(book.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity())));
        }

        order.setTotalAmount(totalAmount);

        // 3. Apply voucher if provided
        BigDecimal discountAmount = BigDecimal.ZERO;
        if (StringUtils.hasText(request.getVoucherCode())) {
            discountAmount = voucherService.applyVoucher(request.getVoucherCode(), totalAmount);
        }
        order.setDiscountAmount(discountAmount);
        order.setFinalAmount(totalAmount.subtract(discountAmount));

        // 4. Create initial status history
        OrderStatusHistory statusHistory = OrderStatusHistory.builder()
                .order(order)
                .oldStatus(null)
                .newStatus(OrderStatus.PENDING)
                .note("Order placed")
                .build();
        order.getStatusHistories().add(statusHistory);

        // 5. Save order (cascades to items and status history)
        Order savedOrder = orderRepository.save(order);

        // 6. Create payment record
        Payment payment = Payment.builder()
                .order(savedOrder)
                .paymentMethod(PaymentMethod.valueOf(request.getPaymentMethod()))
                .amount(savedOrder.getFinalAmount())
                .status(PaymentStatus.PENDING)
                .build();
        paymentRepository.save(payment);

        return orderMapper.toOrderResponse(savedOrder, payment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(Long userId) {
        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return orders.stream()
                .map(order -> {
                    Payment payment = paymentRepository.findByOrderId(order.getId()).orElse(null);
                    return orderMapper.toOrderResponse(order, payment);
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDetailResponse getOrderById(UUID orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        // Verify ownership (userId is null for admin access)
        if (userId != null && !order.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Order", "id", orderId);
        }

        Payment payment = paymentRepository.findByOrderId(orderId).orElse(null);
        return orderMapper.toOrderDetailResponse(order, payment);
    }

    @Override
    @Transactional
    public void updateOrderStatus(UUID orderId, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        OrderStatus newStatus;
        try {
            newStatus = OrderStatus.valueOf(request.getNewStatus());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid order status: " + request.getNewStatus());
        }

        OrderStatusHistory statusHistory = OrderStatusHistory.builder()
                .order(order)
                .oldStatus(order.getStatus())
                .newStatus(newStatus)
                .note(request.getNote())
                .build();
        order.getStatusHistories().add(statusHistory);

        order.setStatus(newStatus);
        orderRepository.save(order);
    }
}
