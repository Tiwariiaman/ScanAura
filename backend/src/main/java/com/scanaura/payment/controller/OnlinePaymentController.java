package com.scanaura.payment.controller;

import com.scanaura.common.response.ApiResponse;
import com.scanaura.payment.dto.*;
import com.scanaura.payment.service.OnlinePaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController @RequiredArgsConstructor
public class OnlinePaymentController {
    private final OnlinePaymentService service;
    @PostMapping("/api/public/q/{qrCode}/orders/{orderId}/online-payment")
    public ResponseEntity<ApiResponse<OnlinePaymentResponse>> start(@PathVariable String qrCode, @PathVariable UUID orderId, @Valid @RequestBody StartOnlinePaymentRequest request) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Payment checkout created.", service.start(qrCode, orderId, request)));
    }
    @GetMapping("/api/public/q/{qrCode}/orders/{orderId}/online-payment")
    public ResponseEntity<ApiResponse<OnlinePaymentResponse>> status(@PathVariable String qrCode, @PathVariable UUID orderId, @RequestParam String customerPhone) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Payment status fetched.", service.customerStatus(qrCode, orderId, customerPhone)));
    }
    @GetMapping("/api/v1/business/online-payments")
    public ResponseEntity<ApiResponse<List<OnlinePaymentResponse>>> list() { return ResponseEntity.ok(new ApiResponse<>(true, "Online payments fetched.", service.listForOwner())); }
    @PostMapping("/api/v1/business/online-payments/{id}/verify")
    public ResponseEntity<ApiResponse<OnlinePaymentResponse>> verify(@PathVariable UUID id, @Valid @RequestBody ReviewOnlinePaymentRequest request) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Payment verified and order marked paid.", service.reviewPaid(id, request)));
    }
    @PostMapping(value = "/api/public/payment-webhooks/youpi", consumes = "application/json")
    public ResponseEntity<Void> webhook(@RequestBody byte[] rawBody, @RequestHeader(value = "X-Gateway-Signature", required = false) String signature,
            @RequestHeader(value = "X-Gateway-Delivery-Id", required = false) String deliveryId, @RequestHeader(value = "X-Gateway-Event", required = false) String event) {
        service.acceptWebhook(rawBody, signature, deliveryId, event); return ResponseEntity.ok().build();
    }
}
