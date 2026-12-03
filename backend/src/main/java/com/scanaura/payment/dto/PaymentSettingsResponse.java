package com.scanaura.payment.dto;

import java.util.List;

public record PaymentSettingsResponse(List<PaymentOptionResponse> options, boolean onlineGatewayConfigured) {}
