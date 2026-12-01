package com.ermapsh.razorpay.vault_service.dto.request;

import com.ermapsh.razorpay.vault_service.validation.ExpiryYear;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.LuhnCheck;

import java.util.UUID;

public record TokenizeRequest(

        @NotBlank(message = "PAN is required")
        @LuhnCheck(message = "Invalid card number")
        @Pattern(regexp = "^[0-9]{13,19}$", message = "PAN length is invalid")
        String pan,

        @NotBlank(message = "cvv is required")
        @Pattern(regexp = "^[0-9]{3,4}$", message = "CVV length is invalid")
        String cvv,

        @NotNull(message = "expiry month is required")
        @Min(value = 1, message = "Expiry month must to between 1 to 12")
        @Min(value = 12, message = "Expiry month must to between 1 to 12")
        Integer expiryMonth,

        @NotNull(message = "Expiry year cannot be null")
        @ExpiryYear
        Integer expiryYear,
        
        @Size(min = 3, message = "Card Holder name should have at 3 characters")
        String cardHolderName,

        UUID customerId
) {
}
