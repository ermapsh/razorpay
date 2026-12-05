package com.ermapsh.razorpay.payment_service.statemachine;

import com.ermapsh.razorpay.common_lib.context.MerchantContext;
import com.ermapsh.razorpay.common_lib.enums.PaymentActor;
import com.ermapsh.razorpay.common_lib.enums.PaymentEvent;
import com.ermapsh.razorpay.common_lib.enums.PaymentStatus;
import com.ermapsh.razorpay.payment_service.entity.Payment;
import com.ermapsh.razorpay.payment_service.entity.PaymentTransitionLog;
import com.ermapsh.razorpay.payment_service.repository.PaymentTransitionLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentTransitionService {
    private final PaymentTransitionLogRepository paymentTransitionLogRepository;
    private final PaymentStateMachine paymentStateMachine;
    private final MerchantContext merchantContext;

    public PaymentStatus apply(Payment payment, PaymentEvent paymentEvent) {

        PaymentStatus fromStatus = payment.getPaymentStatus();

        PaymentStatus toStatus = paymentStateMachine.transition(fromStatus, paymentEvent);

        PaymentTransitionLog log = PaymentTransitionLog.builder()
                .payment(payment)
                .fromStatus(fromStatus)
                .paymentEvent(paymentEvent)
                .toStatus(toStatus)
                .actor(getPaymentActor())
                .occurredAt(LocalDateTime.now())
                .build();

        payment.setPaymentStatus(toStatus);

        paymentTransitionLogRepository.save(log);

        return toStatus;
    }

    private PaymentActor getPaymentActor() {
        try {
            String keyId = merchantContext.getKeyId();
            UUID merchantId = merchantContext.getMerchantId();

            if (keyId != null && !keyId.isBlank()) {
                return PaymentActor.CUSTOMER;
            } else if (merchantId != null) {
                return PaymentActor.MERCHANT;
            }

        } catch (Exception e) {
            log.error("error: {}", e.getMessage());
        }

        return PaymentActor.SYSTEM;
    }
}
