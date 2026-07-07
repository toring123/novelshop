package com.trinh.novelshop.repository;

import com.trinh.novelshop.model.payment.Voucher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VoucherRepository extends JpaRepository<Voucher, Long> {

    Optional<Voucher> findByCodeAndIsActiveTrue(String code);
}
