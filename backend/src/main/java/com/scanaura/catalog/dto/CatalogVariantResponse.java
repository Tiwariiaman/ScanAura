package com.scanaura.catalog.dto;
import lombok.Builder; import lombok.Value; import java.math.BigDecimal; import java.util.UUID;
@Value @Builder public class CatalogVariantResponse { UUID id; String name; BigDecimal price; BigDecimal originalPrice; BigDecimal offerPrice; BigDecimal discountPercentage; Boolean active; Integer displayOrder; }
