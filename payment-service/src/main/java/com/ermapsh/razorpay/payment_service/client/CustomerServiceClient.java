package com.ermapsh.razorpay.payment_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@FeignClient(name = "merchant-service", path = "/internal/customers")
public interface CustomerServiceClient {

    @PostMapping("/{merchantId}/find-or-create")
    UUID findOrCreate(
            @PathVariable UUID merchantId,
            @RequestParam String email,
            @RequestParam String name,
            @RequestParam String phone
    );

}
