package com.ermapsh.razorpay.merchant_service.entity;


import com.ermapsh.razorpay.common_lib.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(
        indexes = {
                @Index(name = "idx_webhook_merchant_id", columnList = "merchant_id, enabled")
        }
)
@Builder
public class MerchantWebhookConfig  extends BaseEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(nullable = false, name = "merchant_id")
    private Merchant merchant;

    @Column(nullable = false, length = 500)
    private String targetUrl;

    @Column(length = 255)
    private String webhookSecret;

    @Column(length = 255)
    private String eventTypes;

    @Column(nullable = false)
    @Builder.Default
    private boolean enabled = true;

    public boolean isSubscribedTo(String eventType){
        if (eventTypes == null || eventTypes.isBlank()){
            return true;
        }
        for (String type: eventTypes.split(",")){
            String trimmed = type.trim();
            if(trimmed.equalsIgnoreCase("ALL") || trimmed.equalsIgnoreCase(eventType)){
                return true;
            }
        }
        return false;
    }
}
