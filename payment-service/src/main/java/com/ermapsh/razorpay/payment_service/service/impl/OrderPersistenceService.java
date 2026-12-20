package com.ermapsh.razorpay.payment_service.service.impl;

import com.ermapsh.razorpay.common_lib.enums.EventAggregateType;
import com.ermapsh.razorpay.common_lib.enums.OrderStatus;
import com.ermapsh.razorpay.payment_service.dto.request.CreateOrderRequest;
import com.ermapsh.razorpay.payment_service.dto.response.CreateOrderResponse;
import com.ermapsh.razorpay.payment_service.entity.Order;
import com.ermapsh.razorpay.payment_service.mapper.CreateOrderResponseMapper;
import com.ermapsh.razorpay.payment_service.outbox.OutboxEventPublisher;
import com.ermapsh.razorpay.payment_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class OrderPersistenceService {
    private final OutboxEventPublisher outboxEventPublisher;
    private final OrderRepository orderRepository;
    private final CreateOrderResponseMapper createOrderResponseMapper;


    @Transactional
    public CreateOrderResponse persist(UUID merchantId, CreateOrderRequest request, UUID customerId, int defaultOrderExpiryMinutes) {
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
}
