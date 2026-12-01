package com.ermapsh.razorpay.merchant_service.service;

import com.ermapsh.razorpay.merchant_service.dto.request.AppUserLogInRequest;
import com.ermapsh.razorpay.merchant_service.dto.request.MerchantSignupRequest;
import com.ermapsh.razorpay.merchant_service.dto.response.AppUserLogInResponse;
import com.ermapsh.razorpay.merchant_service.dto.response.MerchantSignupResponse;

public interface AuthService {
    MerchantSignupResponse signup(MerchantSignupRequest request);
    AppUserLogInResponse login(AppUserLogInRequest request);
}
