package com.ermapsh.razorpay.api_gateway_service.security.exception;

public class GatewayAuthenticationException extends RuntimeException {
    public GatewayAuthenticationException(String message) {
        super(message);
    }
}
