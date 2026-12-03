package com.scanaura.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PaymentOptionUpdateRequest(
        @NotBlank @Size(max = 30) String fulfilmentType,
        @NotBlank @Size(max = 30) String paymentMethod,
        boolean enabled) {}
