package com.scanaura.ordering.dto;

import com.scanaura.common.enums.BusinessType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Getter
@Builder
public class OrderDashboardResponse {
    private BusinessType businessType;
    private long newOrders;
    private long acceptedOrders;
    private long preparingOrders;
    private long readyOrders;
    private long outForDeliveryOrders;
    private long completedOrders;
    private long cancelledOrders;
    private long rejectedOrders;
    private long totalOrders;
    private BigDecimal totalOrderAmount;
    private BigDecimal collectedAmount;
    private BigDecimal pendingAmount;
    private List<OrderResponse> recentOrders;
    private Map<String, Long> countsByStatus;
}
