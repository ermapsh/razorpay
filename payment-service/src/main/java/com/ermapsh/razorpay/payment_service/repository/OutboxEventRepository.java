package com.ermapsh.razorpay.payment_service.repository;

import com.ermapsh.razorpay.common_lib.enums.OutboxStatus;
import com.ermapsh.razorpay.payment_service.entity.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {
    List<OutboxEvent> findByOutboxStatusOrderByCreatedAtAsc(OutboxStatus outboxStatus);
}