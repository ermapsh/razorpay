
package com.ermapsh.razorpay.payment_service.statemachine;

import com.ermapsh.razorpay.common_lib.enums.PaymentEvent;
import com.ermapsh.razorpay.common_lib.enums.PaymentStatus;
import com.ermapsh.razorpay.common_lib.exception.InvalidStateTransitionException;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PaymentStateMachine {

    private record Transition(PaymentStatus from, PaymentEvent event) {}

    private static final Map<Transition, PaymentStatus> TRANSITION = Map.ofEntries(

            // CREATED
            Map.entry(new Transition(PaymentStatus.CREATED, PaymentEvent.AUTHORIZE_ATTEMPT),
                    PaymentStatus.AUTHORIZING),
            Map.entry(new Transition(PaymentStatus.CREATED, PaymentEvent.CANCEL),
                    PaymentStatus.CANCELLED),

            // AUTHORIZING
            Map.entry(new Transition(PaymentStatus.AUTHORIZING, PaymentEvent.AUTHORIZE_SUCCESS),
                    PaymentStatus.AUTHORIZED),
            Map.entry(new Transition(PaymentStatus.AUTHORIZING, PaymentEvent.AUTHORIZE_FAIL),
                    PaymentStatus.FAILED),
            Map.entry(new Transition(PaymentStatus.AUTHORIZING, PaymentEvent.CANCEL),
                    PaymentStatus.CANCELLED),

            // AUTHORIZED
            Map.entry(new Transition(PaymentStatus.AUTHORIZED, PaymentEvent.CAPTURE_REQUEST),
                    PaymentStatus.CAPTURING),
            Map.entry(new Transition(PaymentStatus.AUTHORIZED, PaymentEvent.CAPTURE_TIMEOUT),
                    PaymentStatus.AUTH_EXPIRED),

            // CAPTURING
            Map.entry(new Transition(PaymentStatus.CAPTURING, PaymentEvent.CAPTURE_SUCCESS),
                    PaymentStatus.CAPTURED),
            Map.entry(new Transition(PaymentStatus.CAPTURING, PaymentEvent.CAPTURE_FAIL),
                    PaymentStatus.AUTHORIZED),

            // CAPTURED
            Map.entry(new Transition(PaymentStatus.CAPTURED, PaymentEvent.REFUND_INIT),
                    PaymentStatus.PARTIALLY_REFUNDED),
            Map.entry(new Transition(PaymentStatus.CAPTURED, PaymentEvent.REFUND_COMPLETE),
                    PaymentStatus.REFUNDED),
            Map.entry(new Transition(PaymentStatus.CAPTURED, PaymentEvent.SETTLE),
                    PaymentStatus.SETTLED),

            // PARTIALLY_REFUNDED
            Map.entry(new Transition(PaymentStatus.PARTIALLY_REFUNDED, PaymentEvent.REFUND_COMPLETE),
                    PaymentStatus.REFUNDED),

            // SETTLED
            Map.entry(new Transition(PaymentStatus.SETTLED, PaymentEvent.REFUND_INIT),
                    PaymentStatus.PARTIALLY_REFUNDED)
    );

    public PaymentStatus transition(PaymentStatus current, PaymentEvent event) {

        PaymentStatus next = TRANSITION.get(new Transition(current, event));

        if (next == null) {
            throw new InvalidStateTransitionException(current.name(), event.name());
        }

        return next;
    }
}
