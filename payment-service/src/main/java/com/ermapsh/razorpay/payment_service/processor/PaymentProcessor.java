package com.ermapsh.razorpay.payment_service.processor;

import com.ermapsh.razorpay.common_lib.dto.PaymentProcessorResponse;
import com.ermapsh.razorpay.common_lib.dto.PaymentProcessorRequest;

public interface PaymentProcessor {
    PaymentProcessorResponse charge(PaymentProcessorRequest request);
}
