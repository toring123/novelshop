package com.trinh.novelshop.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {

    private UUID orderId;

    private BigDecimal finalAmount;

    private String status;

    private String paymentStatus;
}
