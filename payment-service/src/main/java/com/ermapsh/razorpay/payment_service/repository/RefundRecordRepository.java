package com.ermapsh.razorpay.payment_service.repository;

import com.ermapsh.razorpay.payment_service.entity.Refund;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RefundRecordRepository extends JpaRepository<Refund, UUID> {
}