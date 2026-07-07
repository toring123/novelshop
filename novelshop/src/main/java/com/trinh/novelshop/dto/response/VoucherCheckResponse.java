package com.trinh.novelshop.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VoucherCheckResponse {

    private Boolean isValid;

    private BigDecimal discountAmount;

    private BigDecimal finalAmount;
}
