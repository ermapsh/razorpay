package com.ermapsh.razorpay.payment_service.service.impl;

import com.ermapsh.razorpay.common_lib.enums.EventAggregateType;
import com.ermapsh.razorpay.common_lib.enums.OrderStatus;
import com.ermapsh.razorpay.common_lib.enums.PaymentEvent;
import com.ermapsh.razorpay.common_lib.enums.PaymentStatus;
import com.ermapsh.razorpay.common_lib.exception.ResourceNotFoundException;
import com.ermapsh.razorpay.payment_service.dto.request.PaymentInitRequest;
import com.ermapsh.razorpay.payment_service.dto.response.PaymentResponse;
import com.ermapsh.razorpay.payment_service.entity.Order;
import com.ermapsh.razorpay.payment_service.entity.Payment;
import com.ermapsh.razorpay.payment_service.gateway.PaymentAdapterGatewayRouter;
import com.ermapsh.razorpay.payment_service.gateway.dto.PaymentRequest;
import com.ermapsh.razorpay.payment_service.gateway.dto.PaymentResult;
import com.ermapsh.razorpay.payment_service.mapper.PaymentMapper;
import com.ermapsh.razorpay.payment_service.outbox.OutboxEventPublisher;
import com.ermapsh.razorpay.payment_service.repository.OrderRepository;
import com.ermapsh.razorpay.payment_service.repository.PaymentRepository;
import com.ermapsh.razorpay.payment_service.saga.PaymentAuthorizationRecorder;
import com.ermapsh.razorpay.payment_service.service.PaymentService;
import com.ermapsh.razorpay.payment_service.statemachine.PaymentTransitionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentAdapterGatewayRouter paymentAdapterGatewayRouter;
    private final PaymentMapper paymentMapper;
    private final PaymentTransitionService paymentTransitionService;
    private final OutboxEventPublisher outboxEventPublisher;
    private final PaymentAuthorizationRecorder paymentAuthorizationRecorder;

    @Override
    // @Transactional(isolation = Isolation.REPEATABLE_READ) // optimistic locking
    // will take care of it, so remove isolation level
    // @Transactional // remove due to implementing saga
    public PaymentResponse initiate(UUID merchantId, PaymentInitRequest request, String idempotencyKey) {
        /*
         * if(paymentMethod == PaymentMethod.CARD){
         *
         * }else if(paymentMethod == PaymentMethod.UPI){
         *
         * }
         * switch (paymentMethod){
         * case CARD -> {}
         *
         * case UPI -> {}
         * }
         *
         * our code should be open for modification/close for modification
         * if we write such like hardcoding condition then we have to write new things
         * here
         *
         * that's why we are going to use
         * Strategy Design Pattern
         */


        log.info("in PaymentServiceImpl {}", request.method());
        // Order order = orderRepository.findByIdAndMerchantId(request.orderId(),
        // merchantId).orElseThrow(()-> {
        // throw new ResourceNotFoundException("Order is Invalid");
        // });

        if (idempotencyKey != null) {
            Optional<PaymentResponse> existing = paymentAdapterGatewayRouter.findExistingAttempt(merchantId, idempotencyKey);
            if (existing.isPresent()) {
                log.info("Idempotency replay for paymentId: {}", existing.get().id());
                return existing.get();
            }
        }

        Payment payment = paymentAuthorizationRecorder.recordPayment(merchantId, request, idempotencyKey);

        PaymentRequest paymentRequest = new PaymentRequest(
                payment.getId(),
                payment.getOrder().getId(),
                merchantId,
                payment.getMoney(),
                payment.getPaymentMethod(),
                payment.getMethodDetails());

        PaymentResult result = null;
        try {
            result = paymentAdapterGatewayRouter.initiate(paymentRequest);
        } catch (Exception e) {
            paymentAuthorizationRecorder.compensateForAuthorizationFailure(payment.getId(),
                    "PAYMENT_GATEWAY_ROUTER_UNREACHABLE", e.getMessage()
            );
        }

        if (result == null) {
            log.error("Gateway returned null result. paymentId: {}", payment.getId());

            return paymentAuthorizationRecorder.compensateForAuthorizationFailure(
                    payment.getId(),
                    "INVALID_GATEWAY_RESPONSE",
                    "Payment gateway returned null result"
            );
        }

        return paymentAuthorizationRecorder.applyGatewayResult(payment.getId(), result);
    }

    @Override
    @Transactional
    public PaymentResponse capture(UUID merchantId, UUID paymentId) {

        // Payment payment = paymentRepository.findById(paymentId).
        // orElseThrow(()-> new ResourceNotFoundException("Payment not found {}"+
        // paymentId));

        // no other thread can read or write a data when previous thread is working on
        // that part with same merchantId and paymentId
        Payment payment = paymentRepository.findByIdAndMerchantIdForUpdate(merchantId, paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found {}" + paymentId));

        // payment.setPaymentStatus(PaymentStatus.CAPTURING);
        paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_REQUEST);
        PaymentResult paymentResult = paymentAdapterGatewayRouter.capture(payment.getPaymentMethod(), paymentId);

        if (paymentResult instanceof PaymentResult.Success success) {

            log.info("Payment captured, paymentId: {}", paymentId);
            // payment.setPaymentStatus(PaymentStatus.CAPTURED);
            paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_SUCCESS);
            payment.setCapturedAt(LocalDateTime.now());

        } else if (paymentResult instanceof PaymentResult.Failure(String errorCode, String errorDescription)) {

            // payment.setPaymentStatus(PaymentStatus.AUTHORIZED);
            paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_FAIL);
            payment.setErrorCode(errorCode);
            payment.setErrorDescription(errorDescription);
            log.info("Payment captured failed, paymentId: {}", paymentId);
            log.info("Payment captured failed, error : {}", errorDescription);

        }

        payment = paymentRepository.save(payment);

        outboxEventPublisher.publish(EventAggregateType.PAYMENT, payment.getId(), "PAYMENT_CREATED",
                Map.of(
                        "orderId", payment.getOrder().getId(),
                        "paymentId", payment.getId(),
                        "merchantId", merchantId.toString(),
                        "paymentStatus", payment.getPaymentStatus().name(),
                        "amountUnits", payment.getOrder().getAmount().getAmountUnits(),
                        "amountCurrency", payment.getOrder().getAmount().getCurrency(),
                        "paymentMethod", payment.getPaymentMethod()
                )
        );

        return paymentMapper.toResponse(payment);
    }

    @Override
    @Transactional
    public void resolveAuthorization(UUID paymentId, Boolean approve, String bankRef, String simBankErrorCode,
                                     String simulatedBankDecline) {

        // Payment payment = paymentRepository.findById(paymentId).orElseThrow(() ->
        // new ResourceNotFoundException("Payment Not found: " + paymentId)
        // );

        Payment payment = paymentRepository.findByIdForUpdate(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment Not found: " + paymentId));

        if (payment.getPaymentStatus() != PaymentStatus.AUTHORIZING) {
            log.warn("payment is not in authorized state, PaymentId:{}, status:{}", paymentId,
                    payment.getPaymentStatus());
            return;
        }

        Order order = payment.getOrder();
        if (approve) {
            /* auto capturing here */
            paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_SUCCESS);
            payment.setBankReference(bankRef);
            payment.setAuthorizedAt(LocalDateTime.now());

            paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_REQUEST);
            PaymentResult captureResult = paymentAdapterGatewayRouter.capture(payment.getPaymentMethod(), paymentId);

            if (captureResult instanceof PaymentResult.Success(String bankReference)) {
                log.info("success result fo resolve authorization, bank: {}", bankReference);
                paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_SUCCESS);
                payment.setCapturedAt(LocalDateTime.now());
                order.setStatus(OrderStatus.PAID);
            } else if (captureResult instanceof PaymentResult.Failure(String errorCode, String errorDescription)) {
                paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_FAIL);
                payment.setErrorCode(errorCode);
                payment.setErrorDescription(errorDescription);
            }

        } else {
            paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_FAIL);
            payment.setErrorCode(simBankErrorCode);
            payment.setErrorDescription(simulatedBankDecline);
        }

        payment = paymentRepository.save(payment);
        order = orderRepository.save(order);

        outboxEventPublisher.publish(EventAggregateType.PAYMENT, payment.getId(), "PAYMENT_CREATED",
                Map.of(
                        "orderId", payment.getOrder().getId().toString(),
                        "paymentId", payment.getId().toString(),
                        "merchantId", payment.getMerchantId().toString(),
                        "paymentStatus", payment.getPaymentStatus().name(),
                        "amountUnits", order.getAmount().getAmountUnits(),
                        "amountCurrency", order.getAmount().getCurrency(),
                        "paymentMethod", payment.getPaymentMethod()
                )
        );
    }
}
