package com.scanaura.payment.controller;

import com.scanaura.common.response.ApiResponse;
import com.scanaura.payment.dto.UpiGatewayCredentialResponse;
import com.scanaura.payment.dto.UpiGatewayCredentialUpdateRequest;
import com.scanaura.payment.service.UpiGatewayCredentialService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController @RequiredArgsConstructor @RequestMapping("/api/v1/business/payment-settings/upi-gateway")
public class UpiGatewayCredentialController {
    private final UpiGatewayCredentialService service;
    @GetMapping public ResponseEntity<ApiResponse<UpiGatewayCredentialResponse>> current() {
        return ResponseEntity.ok(new ApiResponse<>(true, "UPI gateway connection status fetched.", service.current()));
    }
    @PutMapping public ResponseEntity<ApiResponse<UpiGatewayCredentialResponse>> save(@Valid @RequestBody UpiGatewayCredentialUpdateRequest request) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Business UPI merchant credentials encrypted and saved.", service.save(request)));
    }
}
