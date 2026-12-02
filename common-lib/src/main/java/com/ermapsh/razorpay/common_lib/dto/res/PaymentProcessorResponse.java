package com.ermapsh.razorpay.common_lib.dto.res;

public sealed interface PaymentProcessorResponse permits
        PaymentProcessorResponse.Pending,
        PaymentProcessorResponse.Success,
        PaymentProcessorResponse.Failure {

    record Pending(String processorRef) implements PaymentProcessorResponse{}

    record Success(String processorRef, String bankReference)implements PaymentProcessorResponse{}

    record Failure(String errorCode, String errorDescription)implements PaymentProcessorResponse{}
}