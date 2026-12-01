package com.ermapsh.razorpay.merchant_service.dto.response;

import com.ermapsh.razorpay.common_lib.enums.BusinessType;
import com.ermapsh.razorpay.common_lib.enums.MerchantStatus;

import java.util.UUID;

public record MerchantSignupResponse(
    UUID id,
    String name,
    BusinessType businessType,
    String businessName,
    String email,
    MerchantStatus merchantStatus
) {
}
