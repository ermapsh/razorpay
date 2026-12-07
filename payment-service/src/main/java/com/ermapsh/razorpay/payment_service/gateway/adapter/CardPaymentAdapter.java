package com.ermapsh.razorpay.payment_service.gateway.adapter;

import com.ermapsh.razorpay.common_lib.dto.res.PaymentProcessorResponse;
import com.ermapsh.razorpay.common_lib.dto.req.VaultChargeRequest;
import com.ermapsh.razorpay.payment_service.client.VaultServiceClient;
import com.ermapsh.razorpay.payment_service.gateway.PaymentAdapter;
import com.ermapsh.razorpay.payment_service.gateway.dto.PaymentRequest;
import com.ermapsh.razorpay.payment_service.gateway.dto.PaymentResult;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class CardPaymentAdapter implements PaymentAdapter {

    //    private final VaultService vaultService; // instead using feign service
    private final VaultServiceClient vaultServiceClient;

    @Override
    @CircuitBreaker(name = "vault-service")
    @Retry(name = "vault-service")
    public PaymentResult initiate(PaymentRequest request) {
        String token = request.methodDetails().get("token").toString();

        VaultChargeRequest vaultChargeRequest = new VaultChargeRequest(
                request.paymentId(),
                token,
                request.amount(),
                request.methodDetails()
        );

        PaymentProcessorResponse res = vaultServiceClient.charge(vaultChargeRequest);

        return switch (res) {
            case PaymentProcessorResponse.Pending pending -> new PaymentResult.Pending(pending.processorRef());
            case PaymentProcessorResponse.Success success -> new PaymentResult.Success(success.bankReference());
            case PaymentProcessorResponse.Failure failure ->
                    new PaymentResult.Failure(failure.errorCode(), failure.errorDescription());

        };
    }

    @Override
    public PaymentResult capture(UUID paymentId) {
        return new PaymentResult.Success("CARD_REF");
    }
}
