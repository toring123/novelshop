package com.trinh.novelshop.service.impl;

import com.trinh.novelshop.dto.response.VoucherCheckResponse;
import com.trinh.novelshop.exception.BadRequestException;
import com.trinh.novelshop.exception.ResourceNotFoundException;
import com.trinh.novelshop.model.payment.DiscountType;
import com.trinh.novelshop.model.payment.Voucher;
import com.trinh.novelshop.repository.VoucherRepository;
import com.trinh.novelshop.service.VoucherService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class VoucherServiceImpl implements VoucherService {

    private final VoucherRepository voucherRepository;

    @Override
    @Transactional(readOnly = true)
    public VoucherCheckResponse checkVoucher(String code, BigDecimal orderAmount) {
        Voucher voucher = findAndValidateVoucher(code, orderAmount);
        BigDecimal discountAmount = calculateDiscount(voucher, orderAmount);

        return VoucherCheckResponse.builder()
                .isValid(true)
                .discountAmount(discountAmount)
                .finalAmount(orderAmount.subtract(discountAmount))
                .build();
    }

    @Override
    @Transactional
    public BigDecimal applyVoucher(String code, BigDecimal orderAmount) {
        Voucher voucher = findAndValidateVoucher(code, orderAmount);
        BigDecimal discountAmount = calculateDiscount(voucher, orderAmount);

        voucher.setUsedCount(voucher.getUsedCount() + 1);
        voucherRepository.save(voucher);

        return discountAmount;
    }

    private Voucher findAndValidateVoucher(String code, BigDecimal orderAmount) {
        Voucher voucher = voucherRepository.findByCodeAndIsActiveTrue(code)
                .orElseThrow(() -> new ResourceNotFoundException("Voucher", "code", code));

        if (voucher.getUsageLimit() != null && voucher.getUsedCount() >= voucher.getUsageLimit()) {
            throw new BadRequestException("Voucher has reached its usage limit");
        }

        if (voucher.getMinOrderValue() != null && orderAmount.compareTo(voucher.getMinOrderValue()) < 0) {
            throw new BadRequestException(
                    String.format("Order amount must be at least %s to use this voucher", voucher.getMinOrderValue()));
        }

        return voucher;
    }

    private BigDecimal calculateDiscount(Voucher voucher, BigDecimal orderAmount) {
        if (voucher.getDiscountType() == DiscountType.PERCENTAGE) {
            return orderAmount.multiply(voucher.getDiscountValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        } else {
            // FIXED_AMOUNT — discount cannot exceed order amount
            return voucher.getDiscountValue().min(orderAmount);
        }
    }
}
