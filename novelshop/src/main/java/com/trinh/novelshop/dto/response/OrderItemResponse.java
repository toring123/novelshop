package com.trinh.novelshop.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItemResponse {

    private Long bookId;

    private String bookTitle;

    private Integer quantity;

    private BigDecimal unitPrice;
}
