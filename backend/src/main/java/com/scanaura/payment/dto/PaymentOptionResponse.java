package com.scanaura.payment.dto;

public record PaymentOptionResponse(String fulfilmentType, String paymentMethod, boolean enabled, boolean available, String unavailableReason) {}
