package com.scanaura.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record OnlinePaymentResponse(UUID id, UUID orderId, String orderNumber, String customerName,
        String customerPhone, BigDecimal amount, String provider, String providerPaymentId,
        String checkoutUrl, String status, String utr, String gatewayEvent, String reviewNote,
        LocalDateTime createdAt, String orderPaymentStatus) {}
