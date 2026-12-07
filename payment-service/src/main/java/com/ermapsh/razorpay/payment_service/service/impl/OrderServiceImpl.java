package com.ermapsh.razorpay.payment_service.service.impl;

import com.ermapsh.razorpay.common_lib.enums.EventAggregateType;
import com.ermapsh.razorpay.common_lib.enums.OrderStatus;
import com.ermapsh.razorpay.common_lib.exception.BusinessRuleViolationException;
import com.ermapsh.razorpay.common_lib.exception.DuplicateResourceException;
import com.ermapsh.razorpay.common_lib.exception.ResourceNotFoundException;
import com.ermapsh.razorpay.payment_service.client.CustomerServiceClient;
import com.ermapsh.razorpay.payment_service.dto.request.CreateOrderRequest;
import com.ermapsh.razorpay.payment_service.dto.response.CreateOrderResponse;
import com.ermapsh.razorpay.payment_service.dto.response.PaymentResponse;
import com.ermapsh.razorpay.payment_service.entity.Order;
import com.ermapsh.razorpay.payment_service.entity.Payment;
import com.ermapsh.razorpay.payment_service.mapper.CreateOrderResponseMapper;
import com.ermapsh.razorpay.payment_service.mapper.PaymentMapper;
import com.ermapsh.razorpay.payment_service.outbox.OutboxEventPublisher;
import com.ermapsh.razorpay.payment_service.repository.OrderRepository;
import com.ermapsh.razorpay.payment_service.repository.PaymentRepository;
import com.ermapsh.razorpay.payment_service.service.OrderService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    @Value("${payment.order.default_order_expiry_minutes}")
    private int defaultOrderExpiryMinutes;

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final CreateOrderResponseMapper createOrderResponseMapper;
    private final CustomerServiceClient customerServiceClient;
    private final OutboxEventPublisher outboxEventPublisher;

    @Override
    @Transactional
    @CircuitBreaker(name = "merchant-service")
    @Retry(name = "merchant-service")
    public CreateOrderResponse createOrder(UUID merchantId, CreateOrderRequest request) {
//        System.out.println("${defaultOrderExpiryMinutes}");
        if (request.receipt() != null &&
                orderRepository.existsByMerchantIdAndReceipt(merchantId, request.receipt())) {
            throw new DuplicateResourceException("Order with receipt already exists" + request.receipt());
        }

        UUID customerId = null;
        if (request.customer() != null) {
            customerId = customerServiceClient.findOrCreate(
                    merchantId,
                    request.customer().email(),
                    request.customer().name(),
                    request.customer().phone()
            );

            log.info("customerId, {}", customerId);
        }


        Order newOrder = Order.builder().
                receipt(request.receipt()).
                amount(request.amount()).
                notes(request.notes()).
                merchantId(merchantId).
                customerId(customerId).
                status(OrderStatus.CREATED).
                expiresAt(request.expiresAt() != null ? request.expiresAt() : LocalDateTime.now().plusMinutes(defaultOrderExpiryMinutes)).
                build();

        Order savedOrder = orderRepository.save(newOrder);

        outboxEventPublisher.publish(EventAggregateType.ORDER, savedOrder.getId(), "ORDER_CREATE",
                Map.of(
                        "orderId", savedOrder.getId(),
                        "merchantId", merchantId.toString(),
                        "status", savedOrder.getStatus().name(),
                        "amountUnits", savedOrder.getAmount().getAmountUnits(),
                        "amountCurrency", savedOrder.getAmount().getCurrency()
                )
        );

        /*return new CreateOrderResponse(savedOrder.getId(),savedOrder.getMerchantId(),savedOrder.getReceipt(),savedOrder.getAmount(),savedOrder.getStatus(),savedOrder.getAttempts(),savedOrder.getNotes(),savedOrder.getExpiresAt(),null);*/
        return createOrderResponseMapper.toResponse(savedOrder);
    }

    private Order getOrder(UUID orderId, UUID merchantId) {
        return orderRepository.findByIdAndMerchantId(orderId, merchantId).orElseThrow(() ->
                new ResourceNotFoundException("Order Id not found associate with merchant"));
    }

    @Override
    public CreateOrderResponse getOrderById(UUID merchantId, UUID orderId) {
        Order order = getOrder(orderId, merchantId);
//        return modelMapper.map(order, CreateOrderResponse.class);
        return createOrderResponseMapper.toResponse(order);
    }

    @Override
    @Transactional
    public CreateOrderResponse cancel(UUID merchantId, UUID orderId) {
        Order order = getOrder(orderId, merchantId);
        if ((order.getStatus() == OrderStatus.CANCELLED) || (order.getStatus() == OrderStatus.PAID)) {
            throw new BusinessRuleViolationException(400, "Order cannot be cancelled because it is already " + order.getStatus().name());
        }

        order.setStatus(OrderStatus.CANCELLED);
        Order savedOrder = orderRepository.save(order);
//        return modelMapper.map(order, CreateOrderResponse.class);


        outboxEventPublisher.publish(EventAggregateType.ORDER, savedOrder.getId(), "ORDER_CANCELLED",
                Map.of(
                        "orderId", savedOrder.getId(),
                        "merchantId", merchantId.toString(),
                        "status", savedOrder.getStatus().name(),
                        "amountUnits", savedOrder.getAmount().getAmountUnits(),
                        "amountCurrency", savedOrder.getAmount().getCurrency()
                )
        );

        return createOrderResponseMapper.toResponse(order);
    }

    @Override
    public List<PaymentResponse> listPayments(UUID merchantId, UUID orderId) {
        Order order = getOrder(orderId, merchantId);
        List<Payment> list = paymentRepository.findByOrder(order);
        return paymentMapper.toResponseList(list);
//        return list.stream().map((item)->paymentMapper.toResponse(item)).toList();

//                new PaymentResponse(
//                item.getId(),
//                item.getOrder().getId(),
//                item.getMerchantId(),
//                item.getIdempotency(),
//                item.getBankReference(),
//                item.getMoney(),
//                item.getPaymentMethod(),
//                item.getMethodDetails(),
//                item.getPaymentStatus(),
//                item.getErrorCode(),
//                item.getErrorDescription(),
//                item.getAuthorizedAt(),
//                item.getCapturedAt(),
//                item.getFailedAt(),
//                item.getRefundedAt()
//        )

    }

}
