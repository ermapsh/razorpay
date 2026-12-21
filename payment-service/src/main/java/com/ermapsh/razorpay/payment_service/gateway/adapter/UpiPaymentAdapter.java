package com.ermapsh.razorpay.payment_service.gateway.adapter;

import com.ermapsh.razorpay.payment_service.gateway.PaymentAdapter;
import com.ermapsh.razorpay.payment_service.gateway.dto.PaymentRequest;
import com.ermapsh.razorpay.payment_service.gateway.dto.PaymentResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class UpiPaymentAdapter implements PaymentAdapter {

    @Override
    public PaymentResult initiate(PaymentRequest request) {
        log.info("Initiating UPI payment: {}", request.paymentId());

        return new PaymentResult.Pending(
                "UPI_REG_" + UUID.randomUUID()
        );
    }

    @Override
    public PaymentResult capture(UUID paymentId) {
        return new PaymentResult.Success("UPI_REF");
    }
}