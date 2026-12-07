package com.ermapsh.razorpay.payment_service.service;

import com.ermapsh.razorpay.payment_service.dto.request.PaymentInitRequest;
import com.ermapsh.razorpay.payment_service.dto.response.PaymentResponse;

import java.util.UUID;


public interface PaymentService {
    PaymentResponse initiate(UUID merchantId, PaymentInitRequest request, String idempotencyKey);

    PaymentResponse capture(UUID merchantId, UUID paymentId);

    void resolveAuthorization(UUID paymentId, Boolean approve, String bankRef, String simBankErrorCode, String simulatedBankDecline);
}
