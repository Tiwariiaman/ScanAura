package com.scanaura.payment.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record PaymentSettingsUpdateRequest(@NotNull List<@Valid PaymentOptionUpdateRequest> options) {}
