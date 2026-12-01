package com.ermapsh.razorpay.merchant_service.dto.request;


import com.ermapsh.razorpay.common_lib.enums.Environment;

public record CreateApiRequest(
        Environment environment
) {
}
