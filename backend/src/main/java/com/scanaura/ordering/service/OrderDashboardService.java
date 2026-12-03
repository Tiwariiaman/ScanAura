package com.scanaura.ordering.service;

import com.scanaura.business.entity.Business;
import com.scanaura.business.repository.BusinessRepository;
import com.scanaura.common.enums.BusinessType;
import com.scanaura.common.exception.BusinessException;
import com.scanaura.common.util.SecurityUtil;
import com.scanaura.ordering.dto.*;
import com.scanaura.ordering.enums.OrderStatus;
import com.scanaura.ordering.enums.PaymentStatus;
import com.scanaura.ordering.repository.CustomerOrderRepository;
import com.scanaura.ordering.repository.OrderStatusHistoryRepository;
import com.scanaura.subscription.service.PlanFeatureAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderDashboardService {
    private final BusinessRepository businesses;
    private final CustomerOrderRepository orders;
    private final OrderStatusHistoryRepository history;
    private final PlanFeatureAccessService featureAccess;

    @Transactional(readOnly = true)
    public OrderDashboardResponse getDashboard() {
        Business business = businesses.findByOwner(SecurityUtil.getCurrentUser())
                .orElseThrow(() -> new BusinessException("Business not found."));
        if (business.getBusinessType() == BusinessType.HOTEL) {
            featureAccess.requireBusinessFeature(business, "HOTEL_OPERATIONS");
        } else {
            featureAccess.requireBusinessFeature(business, "FULL_ORDERING");
        }

        Map<String, Long> counts = new LinkedHashMap<>();
        for (OrderStatus status : OrderStatus.values()) {
            counts.put(status.name(), orders.countByBusinessAndStatus(business, status));
        }

        List<OrderStatus> excludedFromFinancials = List.of(OrderStatus.CANCELLED, OrderStatus.REJECTED);
        BigDecimal totalOrderAmount = orders.sumValidOrderAmount(business, excludedFromFinancials);
        BigDecimal collectedAmount = orders.sumAmountByPaymentStatus(business, excludedFromFinancials, PaymentStatus.PAID);
        totalOrderAmount = totalOrderAmount == null ? BigDecimal.ZERO : totalOrderAmount;
        collectedAmount = collectedAmount == null ? BigDecimal.ZERO : collectedAmount;
        BigDecimal pendingAmount = totalOrderAmount.subtract(collectedAmount).max(BigDecimal.ZERO);

        List<OrderResponse> recent = orders.findTop100ByBusinessOrderByCreatedAtDesc(business).stream()
                .map(order -> OrderResponse.builder()
                        .id(order.getId())
                        .orderNumber(order.getOrderNumber())
                        .businessName(business.getBusinessName())
                        .businessType(business.getBusinessType())
                        .businessPhone(business.getPhone())
                        .businessAddress(business.getAddress())
                        .businessCity(business.getCity())
                        .businessState(business.getState())
                        .businessCountry(business.getCountry())
                        .businessPincode(business.getPincode())
                        .businessLogoUrl(business.getLogoUrl())
                        .customerName(order.getCustomerName())
                        .customerPhone(order.getCustomerPhone())
                        .customerEmail(order.getCustomerEmail())
                        .fulfilmentType(order.getFulfilmentType())
                        .paymentMethod(order.getPaymentMethod())
                        .paymentStatus(order.getPaymentStatus())
                        .status(order.getStatus())
                        .tableNumber(order.getTableNumber())
                        .roomNumber(order.getRoomNumber())
                        .deliveryAddress(order.getDeliveryAddress())
                        .customerNote(order.getCustomerNote())
                        .subtotal(order.getSubtotal())
                        .additionalCharges(order.getAdditionalCharges())
                        .grandTotal(order.getGrandTotal())
                        .createdAt(order.getCreatedAt())
                        .items(order.getItems().stream().map(item -> OrderItemResponse.builder()
                                .id(item.getId())
                                .catalogId(item.getCatalog() == null ? null : item.getCatalog().getId())
                                .serviceId(item.getService() == null ? null : item.getService().getId())
                                .packageId(item.getServicePackage() == null ? null : item.getServicePackage().getId())
                                .itemName(item.getItemName())
                                .quantity(item.getQuantity())
                                .unitPrice(item.getUnitPrice())
                                .lineTotal(item.getLineTotal())
                                .note(item.getNote())
                                .build()).toList())
                        .statusHistory(history.findByOrder_IdOrderByCreatedAtAsc(order.getId()).stream()
                                .map(entry -> OrderStatusHistoryResponse.builder()
                                        .status(entry.getStatus())
                                        .changedBy(entry.getChangedBy())
                                        .note(entry.getNote())
                                        .createdAt(entry.getCreatedAt())
                                        .build()).toList())
                        .build()).toList();

        return OrderDashboardResponse.builder()
                .businessType(business.getBusinessType())
                .newOrders(counts.getOrDefault("PENDING", 0L))
                .acceptedOrders(counts.getOrDefault("ACCEPTED", 0L))
                .preparingOrders(counts.getOrDefault("PREPARING", 0L))
                .readyOrders(counts.getOrDefault("READY", 0L))
                .outForDeliveryOrders(counts.getOrDefault("OUT_FOR_DELIVERY", 0L))
                .completedOrders(counts.getOrDefault("COMPLETED", 0L))
                .cancelledOrders(counts.getOrDefault("CANCELLED", 0L))
                .rejectedOrders(counts.getOrDefault("REJECTED", 0L))
                .totalOrders(counts.entrySet().stream().filter(entry -> !entry.getKey().equals(OrderStatus.CANCELLED.name()) && !entry.getKey().equals(OrderStatus.REJECTED.name())).mapToLong(Map.Entry::getValue).sum())
                .totalOrderAmount(totalOrderAmount)
                .collectedAmount(collectedAmount)
                .pendingAmount(pendingAmount)
                .recentOrders(recent)
                .countsByStatus(counts)
                .build();
    }
}
