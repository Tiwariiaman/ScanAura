package com.scanaura.payment.repository;

import com.scanaura.payment.entity.OnlinePaymentWebhookReceipt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface OnlinePaymentWebhookReceiptRepository extends JpaRepository<OnlinePaymentWebhookReceipt, UUID> {
    boolean existsByDeliveryId(String deliveryId);
}
