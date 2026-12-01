package com.ermapsh.razorpay.payment_service.processor.strategy;

import com.ermapsh.razorpay.common_lib.util.RandomizerUtil;
import com.ermapsh.razorpay.payment_service.processor.PaymentProcessor;
import com.ermapsh.razorpay.payment_service.processor.dto.PaymentProcessorRequest;
import com.ermapsh.razorpay.payment_service.processor.dto.PaymentProcessorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
// payment gateway/adapter ->  processor- > banking util
public class NetBankingPaymentProcessor implements PaymentProcessor {

    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {

        final String BANK_CODE_FAIL = "BANK_CODE_FAIL";

        String bankCode = request.methodDetails() != null ?
                request.methodDetails().get("bank").toString(): null;

        log.info("Bankcode: {}", bankCode);

        // simulation
        if(BANK_CODE_FAIL.equals(bankCode)){
            return new PaymentProcessorResponse.Failure("BANK_REJECTED",
                    "Bank rejected the transaction registration");
        }

        String processorRef = "NBK_PROCESSOR" + RandomizerUtil.randomBase64(16);
        return new PaymentProcessorResponse.Pending(processorRef);
    }

}
