package com.ermapsh.razorpay.payment_service.processor;

import com.ermapsh.razorpay.payment_service.processor.dto.PaymentProcessorRequest;
import com.ermapsh.razorpay.payment_service.processor.dto.PaymentProcessorResponse;

public interface PaymentProcessor {
    PaymentProcessorResponse charge(PaymentProcessorRequest request);
}
