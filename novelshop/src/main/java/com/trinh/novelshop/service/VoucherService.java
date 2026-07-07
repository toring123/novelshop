package com.trinh.novelshop.service;

import com.trinh.novelshop.dto.response.VoucherCheckResponse;

import java.math.BigDecimal;

public interface VoucherService {

    VoucherCheckResponse checkVoucher(String code, BigDecimal orderAmount);

    /**
     * Validates and applies a voucher, incrementing its used count.
     * Returns the discount amount to subtract from the order total.
     */
    BigDecimal applyVoucher(String code, BigDecimal orderAmount);
}
