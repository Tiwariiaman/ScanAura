package com.scanaura.ordering.dto;
import lombok.Builder; import lombok.Value; import java.math.BigDecimal; import java.util.UUID;
@Value @Builder public class OrderItemResponse { UUID id; UUID catalogId; UUID variantId; String variantName; UUID serviceId; UUID packageId; String itemName; Integer quantity; BigDecimal unitPrice; BigDecimal lineTotal; String note; }
