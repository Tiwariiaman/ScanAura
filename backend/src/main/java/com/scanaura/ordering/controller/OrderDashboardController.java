package com.scanaura.ordering.controller;

import com.scanaura.common.response.ApiResponse;
import com.scanaura.ordering.dto.OrderDashboardResponse;
import com.scanaura.ordering.service.OrderDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderDashboardController {
    private final OrderDashboardService service;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<OrderDashboardResponse>> dashboard() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Order dashboard fetched.", service.getDashboard()));
    }
}
