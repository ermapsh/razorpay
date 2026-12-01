package com.ermapsh.razorpay.payment_service.processor.strategy;

import com.ermapsh.razorpay.payment_service.processor.PaymentProcessor;
import com.ermapsh.razorpay.payment_service.processor.dto.PaymentProcessorRequest;
import com.ermapsh.razorpay.payment_service.processor.dto.PaymentProcessorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class WalletProcessor implements PaymentProcessor {
    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        return null;
    }
}
