package com.trinh.novelshop.controller;

import com.trinh.novelshop.dto.response.VoucherCheckResponse;
import com.trinh.novelshop.service.VoucherService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/vouchers")
@RequiredArgsConstructor
public class VoucherController {

    private final VoucherService voucherService;

    /**
     * GET /api/v1/vouchers/check?code=...&orderAmount=...
     * Validate a voucher code and preview the discount.
     */
    @GetMapping("/check")
    public ResponseEntity<VoucherCheckResponse> checkVoucher(
            @RequestParam String code,
            @RequestParam BigDecimal orderAmount
    ) {
        return ResponseEntity.ok(voucherService.checkVoucher(code, orderAmount));
    }
}
