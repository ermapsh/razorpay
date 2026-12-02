package com.ermapsh.razorpay.merchant_service.controller;

import com.ermapsh.razorpay.common_lib.context.MerchantContext;
import com.ermapsh.razorpay.common_lib.dto.res.ApiResponse;
import com.ermapsh.razorpay.merchant_service.dto.request.CreateApiRequest;
import com.ermapsh.razorpay.merchant_service.dto.response.ApiKeyCreateResponse;
import com.ermapsh.razorpay.merchant_service.dto.response.GetAllApiByMerchant;
import com.ermapsh.razorpay.merchant_service.service.ApiKeyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/merchant/api-keys")
@RequiredArgsConstructor
public class ApiKeyController {

    private final ApiKeyService apiKeyService;
    private final MerchantContext merchantContext;

    @PostMapping
    public ResponseEntity<ApiResponse<ApiKeyCreateResponse>> createApiKey(@Valid @RequestBody CreateApiRequest request) {
        return ApiResponse.created(
                "API key created successfully",
                apiKeyService.create(merchantContext.getMerchantId(), request)
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<GetAllApiByMerchant>>> listByMerchant() {
        return ApiResponse.ok(
                "API keys fetched successfully",
                apiKeyService.listByMerchant(merchantContext.getMerchantId())
        );
    }

    @DeleteMapping("/{keyId}")
    public ResponseEntity<ApiResponse<Void>> revoke(@PathVariable UUID keyId) {
        apiKeyService.revoke(merchantContext.getMerchantId(), keyId);
        return ApiResponse.ok(
                "API key revoke successfully",
                null
        );
    }

    @PostMapping("/{keyId}/rotate")
    public ResponseEntity<ApiResponse<ApiKeyCreateResponse>> rotateKey(@PathVariable UUID keyId) {
        return ApiResponse.ok(
                "API key rotated successfully",
                apiKeyService.rotateKey(merchantContext.getMerchantId(), keyId)
        );
    }

}
