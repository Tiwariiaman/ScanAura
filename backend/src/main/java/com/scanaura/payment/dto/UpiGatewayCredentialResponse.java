package com.scanaura.payment.dto;

public record UpiGatewayCredentialResponse(boolean configured, String merchantIdMasked, boolean gatewayEndpointConfigured) {}
