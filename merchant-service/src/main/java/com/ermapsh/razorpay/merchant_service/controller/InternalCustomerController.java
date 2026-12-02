package com.ermapsh.razorpay.merchant_service.controller;

import com.ermapsh.razorpay.merchant_service.service.CustomerService; // Adjust package/service name if needed
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/customers")
public class InternalCustomerController {

    private final CustomerService customerService;

    @PostMapping("/{merchantId}/find-or-create")
    public UUID findOrCreate(
            @PathVariable UUID merchantId,
            @RequestParam String email,
            @RequestParam String name,
            @RequestParam String phone
    ) {
        return customerService.findOrCreate(merchantId, email, name, phone);
    }
}
