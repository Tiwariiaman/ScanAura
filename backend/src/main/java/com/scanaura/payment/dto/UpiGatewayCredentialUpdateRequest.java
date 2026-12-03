package com.scanaura.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpiGatewayCredentialUpdateRequest(
        @NotBlank @Size(max = 100) String merchantId,
        @NotBlank @Size(min = 20, max = 300) String merchantApiKey,
        @NotBlank @Size(min = 20, max = 300) String webhookSecret
) {}
