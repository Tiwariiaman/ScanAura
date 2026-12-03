package com.scanaura.services.dto;
import lombok.Builder; import lombok.Value; import java.math.BigDecimal; import java.util.List; import java.util.UUID;
@Value @Builder public class ServicePackageResponse { UUID id; String name; String description; BigDecimal originalPrice; BigDecimal offerPrice; BigDecimal effectivePrice; Integer durationMinutes; Boolean active; List<UUID> serviceIds; List<String> serviceNames; }
