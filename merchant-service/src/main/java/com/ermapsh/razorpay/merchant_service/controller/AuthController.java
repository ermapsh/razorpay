package com.ermapsh.razorpay.merchant_service.controller;

import com.ermapsh.razorpay.common_lib.dto.res.ApiResponse;
import com.ermapsh.razorpay.merchant_service.dto.request.AppUserLogInRequest;
import com.ermapsh.razorpay.merchant_service.dto.request.MerchantSignupRequest;
import com.ermapsh.razorpay.merchant_service.dto.response.AppUserLogInResponse;
import com.ermapsh.razorpay.merchant_service.dto.response.MerchantSignupResponse;
import com.ermapsh.razorpay.merchant_service.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("signup")
    public ResponseEntity<ApiResponse<MerchantSignupResponse>> signup(@RequestBody @Valid MerchantSignupRequest request) {
        MerchantSignupResponse response = authService.signup(request);
        return ApiResponse.created(
                "Merchant created successfully",
                response
        );
    }

    @PostMapping("login")
    public ResponseEntity<ApiResponse<AppUserLogInResponse>> login(@RequestBody @Valid AppUserLogInRequest request) {
        AppUserLogInResponse response = authService.login(request);
        return ApiResponse.created(
                "User fetch successfully",
                response
        );
    }

}
