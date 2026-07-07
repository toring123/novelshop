package com.trinh.novelshop.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentWebhookRequest {

    @NotBlank(message = "Transaction ID is required")
    private String transactionId;

    @NotNull(message = "Order ID is required")
    private UUID orderId;

    @NotBlank(message = "Status is required")
    private String status;

    @NotNull(message = "Amount is required")
    private BigDecimal amount;
}
