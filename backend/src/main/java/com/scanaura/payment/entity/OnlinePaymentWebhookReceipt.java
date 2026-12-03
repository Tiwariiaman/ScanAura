package com.scanaura.payment.entity;

import com.scanaura.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Entity @Table(name = "online_payment_webhook_receipts", uniqueConstraints = @UniqueConstraint(name = "uk_online_payment_delivery", columnNames = "delivery_id")) @Getter @Setter
public class OnlinePaymentWebhookReceipt extends BaseEntity {
    @Column(name = "delivery_id", length = 100, nullable = false) private String deliveryId;
    @Column(name = "provider_payment_id", length = 80, nullable = false) private String providerPaymentId;
    @Column(name = "event_name", length = 40, nullable = false) private String eventName;
}
