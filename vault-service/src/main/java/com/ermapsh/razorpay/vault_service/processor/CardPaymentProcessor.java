package com.ermapsh.razorpay.vault_service.processor;

import com.ermapsh.razorpay.common_lib.dto.req.PaymentProcessorRequest;
import com.ermapsh.razorpay.common_lib.dto.res.PaymentProcessorResponse;
import com.ermapsh.razorpay.common_lib.util.RandomizerUtil;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
@Slf4j
@RequiredArgsConstructor
// payment processor call here different type of cards here visa, mastercard and many more
public class CardPaymentProcessor {

    public final String PAN_CARD_DECLINED = "4000000000000002";
    public final String PAN_CARD_EXPIRED = "4000000000000069";

    @Bulkhead(name = "vault-card-processor", type = Bulkhead.Type.THREADPOOL) // async behaviour
    public CompletableFuture<PaymentProcessorResponse> charge(PaymentProcessorRequest request) {

        String pan = request.pan();

        if (PAN_CARD_DECLINED.equals(pan)) {
            return CompletableFuture.completedFuture(new PaymentProcessorResponse.Failure("CARD_DECLINED", "Card declined by the bank"));
        }

        if (PAN_CARD_EXPIRED.equals(pan)) {
            return CompletableFuture.completedFuture(new PaymentProcessorResponse.Failure("CARD_EXPIRED", "Card has expired"));
        }

        String processorRef = "CARD_PROCESSOR" + RandomizerUtil.randomBase64(16);

        return CompletableFuture.completedFuture(new PaymentProcessorResponse.Pending(processorRef));
    }
}
