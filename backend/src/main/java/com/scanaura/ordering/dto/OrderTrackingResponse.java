package com.scanaura.ordering.dto;

import com.scanaura.common.enums.BusinessType;
import com.scanaura.ordering.enums.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/** Full customer-safe order payload. The same snapshot powers tracking and the receipt. */
public record OrderTrackingResponse(
        UUID id,
        String orderNumber,
        String businessName,
        BusinessType businessType,
        String businessPhone,
        String businessAddress,
        String businessCity,
        String businessState,
        String businessCountry,
        String businessPincode,
        String businessLogoUrl,
        String customerName,
        String customerPhone,
        FulfilmentType fulfilmentType,
        PaymentMethod paymentMethod,
        PaymentStatus paymentStatus,
        OrderStatus status,
        String tableNumber,
        String roomNumber,
        String deliveryAddress,
        String customerNote,
        BigDecimal subtotal,
        BigDecimal additionalCharges,
        BigDecimal grandTotal,
        LocalDateTime createdAt,
        List<OrderItemResponse> items,
        List<OrderStatusHistoryResponse> statusHistory
) {}
