package com.scanaura.hotel.dto;
import jakarta.validation.constraints.*; import java.math.BigDecimal;
public record CreateFolioChargeRequest(@NotBlank @Size(max=160) String description,@NotNull @DecimalMin("0.01") BigDecimal amount,@Size(max=40) String referenceType,@Size(max=80) String referenceId) {}
