package com.scanaura.payment.entity;

import com.scanaura.common.entity.BaseEntity;
import com.scanaura.ordering.entity.CustomerOrder;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "online_payment_attempts", indexes = {
        @Index(name = "idx_online_payment_order", columnList = "order_id, created_at"),
        @Index(name = "idx_online_payment_provider_id", columnList = "provider_payment_id")
})
@Getter @Setter
public class OnlinePaymentAttempt extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private CustomerOrder order;

    @Column(name = "provider", nullable = false, length = 30)
    private String provider;
    @Column(name = "provider_payment_id", length = 80, unique = true)
    private String providerPaymentId;
    @Column(name = "provider_order_id", length = 80)
    private String providerOrderId;
    @Column(name = "webhook_secret_snapshot_encrypted", length = 1000, nullable = false)
    private String webhookSecretSnapshotEncrypted;
    @Column(name = "checkout_url", length = 1000)
    private String checkoutUrl;
    @Column(name = "status", nullable = false, length = 40)
    private String status = "INITIATED";
    @Column(name = "utr", length = 40)
    private String utr;
    @Column(name = "gateway_event", length = 40)
    private String gatewayEvent;
    @Column(name = "gateway_delivery_id", length = 100)
    private String gatewayDeliveryId;
    @Column(name = "review_note", length = 500)
    private String reviewNote;
}
