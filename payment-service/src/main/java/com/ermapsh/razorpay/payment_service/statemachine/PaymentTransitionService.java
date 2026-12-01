package com.ermapsh.razorpay.payment_service.statemachine;

import com.ermapsh.razorpay.common_lib.enums.PaymentActor;
import com.ermapsh.razorpay.common_lib.enums.PaymentEvent;
import com.ermapsh.razorpay.common_lib.enums.PaymentStatus;
import com.ermapsh.razorpay.payment_service.entity.Payment;
import com.ermapsh.razorpay.payment_service.entity.PaymentTransitionLog;
import com.ermapsh.razorpay.payment_service.repository.PaymentTransitionLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentTransitionService {
    private final PaymentTransitionLogRepository paymentTransitionLogRepository;
    private final PaymentStateMachine paymentStateMachine;

    public PaymentStatus apply(Payment payment, PaymentEvent paymentEvent) {

        PaymentStatus fromStatus = payment.getPaymentStatus();

        PaymentStatus toStatus = paymentStateMachine.transition(fromStatus, paymentEvent);

        PaymentTransitionLog log = PaymentTransitionLog.builder()
                .payment(payment)
                .fromStatus(fromStatus)
                .paymentEvent(paymentEvent)
                .toStatus(toStatus)
                .actor(PaymentActor.SYSTEM)
                .occurredAt(LocalDateTime.now())
                .build();

        payment.setPaymentStatus(toStatus);

        paymentTransitionLogRepository.save(log);

        return toStatus;
    }
}
