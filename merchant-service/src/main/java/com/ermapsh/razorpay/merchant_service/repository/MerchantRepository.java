package com.ermapsh.razorpay.merchant_service.repository;

import com.ermapsh.razorpay.common_lib.enums.MerchantStatus;
import com.ermapsh.razorpay.merchant_service.entity.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MerchantRepository extends JpaRepository<Merchant, UUID> {
    boolean existsByEmail(String email);
    boolean existsByBusinessName(String s);
    List<Merchant> findByStatus(MerchantStatus merchantStatus);
}