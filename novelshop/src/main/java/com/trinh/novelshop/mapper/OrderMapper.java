package com.trinh.novelshop.mapper;

import com.trinh.novelshop.dto.response.OrderDetailResponse;
import com.trinh.novelshop.dto.response.OrderItemResponse;
import com.trinh.novelshop.dto.response.OrderResponse;
import com.trinh.novelshop.dto.response.StatusHistoryResponse;
import com.trinh.novelshop.model.order.Order;
import com.trinh.novelshop.model.order.OrderItem;
import com.trinh.novelshop.model.order.OrderStatusHistory;
import com.trinh.novelshop.model.payment.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {

        @Mapping(target = "orderId", source = "order.id")
        @Mapping(target = "finalAmount", source = "order.finalAmount")
        @Mapping(target = "status", expression = "java(order.getStatus().name())")
        @Mapping(target = "paymentStatus", expression = "java(payment != null ? payment.getStatus().name() : null)")
        OrderResponse toOrderResponse(Order order, Payment payment);

        @Mapping(target = "orderId", source = "order.id")
        @Mapping(target = "totalAmount", source = "order.totalAmount")
        @Mapping(target = "discountAmount", source = "order.discountAmount")
        @Mapping(target = "finalAmount", source = "order.finalAmount")
        @Mapping(target = "status", expression = "java(order.getStatus().name())")
        @Mapping(target = "shippingAddress", source = "order.shippingAddress")
        @Mapping(target = "paymentStatus", expression = "java(payment != null ? payment.getStatus().name() : null)")
        @Mapping(target = "createdAt", source = "order.createdAt")
        @Mapping(target = "updatedAt", source = "order.updatedAt")
        @Mapping(target = "items", source = "order.orderItems")
        @Mapping(target = "statusHistories", source = "order.statusHistories")
        OrderDetailResponse toOrderDetailResponse(Order order, Payment payment);

        @Mapping(target = "bookId", source = "book.id")
        @Mapping(target = "bookTitle", source = "book.title")
        OrderItemResponse toOrderItemResponse(OrderItem item);

        @Mapping(target = "oldStatus", expression = "java(history.getOldStatus() != null ? history.getOldStatus().name() : null)")
        @Mapping(target = "newStatus", expression = "java(history.getNewStatus().name())")
        StatusHistoryResponse toStatusHistoryResponse(OrderStatusHistory history);
}
