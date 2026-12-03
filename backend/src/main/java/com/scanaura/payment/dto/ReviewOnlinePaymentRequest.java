package com.scanaura.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReviewOnlinePaymentRequest(@NotBlank @Size(max = 500) String bankVerificationNote) {}
