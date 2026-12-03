package com.scanaura.hotel.dto;
import jakarta.validation.constraints.*; import java.math.BigDecimal;
public record RecordFolioPaymentRequest(@NotNull @DecimalMin("0.01") BigDecimal amount,@NotBlank @Pattern(regexp="CASH|UPI|CARD|BANK_TRANSFER|OTHER") String paymentMethod,@Size(max=120) String reference) {}
