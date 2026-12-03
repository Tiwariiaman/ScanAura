package com.scanaura.payment.controller;

import com.scanaura.common.response.ApiResponse;
import com.scanaura.payment.dto.PaymentSettingsResponse;
import com.scanaura.payment.dto.PaymentSettingsUpdateRequest;
import com.scanaura.payment.service.PaymentSettingsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController @RequiredArgsConstructor @RequestMapping("/api/v1/business/payment-settings")
public class PaymentSettingsController {
    private final PaymentSettingsService service;
    @GetMapping public ResponseEntity<ApiResponse<PaymentSettingsResponse>> get() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Payment settings fetched.", service.current()));
    }
    @PutMapping public ResponseEntity<ApiResponse<PaymentSettingsResponse>> update(@Valid @RequestBody PaymentSettingsUpdateRequest request) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Payment settings updated.", service.update(request)));
    }
}
