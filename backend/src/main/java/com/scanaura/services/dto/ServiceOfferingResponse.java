package com.scanaura.services.dto;
import lombok.Builder; import lombok.Value;
import java.math.BigDecimal; import java.util.UUID;
@Value @Builder
public class ServiceOfferingResponse {
    UUID id; UUID categoryId; String categoryName; String name; String description;
    BigDecimal originalPrice; BigDecimal offerPrice; BigDecimal effectivePrice;
    Integer discountPercent; Integer durationMinutes; String imageUrl;
    Boolean available; Boolean active; Integer displayOrder;
}
