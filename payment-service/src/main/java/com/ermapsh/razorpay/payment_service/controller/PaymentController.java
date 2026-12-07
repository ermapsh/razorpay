package com.ermapsh.razorpay.payment_service.controller;

import com.ermapsh.razorpay.common_lib.context.MerchantContext;
import com.ermapsh.razorpay.common_lib.dto.res.ApiResponse;
import com.ermapsh.razorpay.payment_service.dto.request.PaymentInitRequest;
import com.ermapsh.razorpay.payment_service.dto.response.PaymentResponse;
import com.ermapsh.razorpay.payment_service.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final MerchantContext merchantContext;

    @PostMapping("")
    public ResponseEntity<ApiResponse<PaymentResponse>> initiate(@Valid @RequestBody PaymentInitRequest request, @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKey) {
        UUID merchantId = merchantContext.getMerchantId();

        return ApiResponse.created("Payment initiated", paymentService.initiate(merchantId, request, idempotencyKey));
    }

    @PostMapping("/{paymentId}/capture")
    public ResponseEntity<ApiResponse<PaymentResponse>> capture(@RequestParam UUID paymentId) {
        UUID merchantId = merchantContext.getMerchantId();
        return ApiResponse.ok("Payment capture", paymentService.capture(merchantId, paymentId));
    }

}
