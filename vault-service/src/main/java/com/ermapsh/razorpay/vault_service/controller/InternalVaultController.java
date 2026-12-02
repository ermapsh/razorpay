
package com.ermapsh.razorpay.vault_service.controller;

import com.ermapsh.razorpay.common_lib.dto.PaymentProcessorResponse;
import com.ermapsh.razorpay.common_lib.dto.VaultChargeRequest;

import com.ermapsh.razorpay.vault_service.service.VaultService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/vault")
@RequiredArgsConstructor
public class InternalVaultController {

    private final VaultService vaultService;

    @PostMapping("/charge")
    public PaymentProcessorResponse charge(
            @RequestBody VaultChargeRequest request
    ) {
        return vaultService.charge(request);
    }
}
