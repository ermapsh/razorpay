package com.ermapsh.razorpay.payment_service.entity;

import com.ermapsh.razorpay.common_lib.entity.BaseEntity;
import com.ermapsh.razorpay.common_lib.entity.Money;
import com.ermapsh.razorpay.common_lib.enums.PaymentMethod;
import com.ermapsh.razorpay.common_lib.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "payments",
        indexes = {
                @Index(name = "idx_payment_id_order_id", columnList = "id, order_id"),
                @Index(name = "idx_payment_id_order_id_merchant_id", columnList = "id, order_id, merchant_id"),
                @Index(name = "idx_payment_merchant_idempotency", columnList = "merchant_id, idempotency_key", unique = true )
        }
)
@Builder
public class Payment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(nullable = false)
    private UUID merchantId;

    @Column(length = 100, nullable = false)
    @Builder.Default
    private String idempotency = UUID.randomUUID().toString();

    @Column(length = 100)
    private String bankReference;


    @Column(length = 100)
    private String processorReference;

    @Embedded
    private Money money;

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> methodDetails;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus = PaymentStatus.CREATED;

    @Column(length = 100)
    private String errorCode;

    @Column(length = 255)
    private String errorDescription;

    private LocalDateTime authorizedAt;

    private LocalDateTime capturedAt;

    private LocalDateTime failedAt;

    private LocalDateTime refundedAt;

    private LocalDateTime settledAt;
}
