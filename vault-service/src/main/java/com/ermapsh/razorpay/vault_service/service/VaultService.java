package com.ermapsh.razorpay.vault_service.service;

import com.ermapsh.razorpay.common_lib.dto.res.PaymentProcessorResponse;
import com.ermapsh.razorpay.common_lib.dto.req.VaultChargeRequest;
import com.ermapsh.razorpay.vault_service.dto.request.TokenizeRequest;
import com.ermapsh.razorpay.vault_service.dto.response.TokenizeResponse;
import jakarta.validation.Valid;

import java.util.UUID;

public interface VaultService {
    public TokenizeResponse tokenize(@Valid TokenizeRequest request, UUID merchantId);

    PaymentProcessorResponse charge(VaultChargeRequest request);
}
