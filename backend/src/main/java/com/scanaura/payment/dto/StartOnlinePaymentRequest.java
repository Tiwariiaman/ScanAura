package com.scanaura.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StartOnlinePaymentRequest(@NotBlank @Size(max = 24) String customerPhone) {}
