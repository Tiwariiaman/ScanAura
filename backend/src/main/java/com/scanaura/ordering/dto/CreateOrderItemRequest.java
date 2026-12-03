package com.scanaura.ordering.dto;
import jakarta.validation.constraints.Max; import jakarta.validation.constraints.Min; import jakarta.validation.constraints.NotNull; import lombok.Getter; import lombok.Setter; import java.util.UUID;
@Getter @Setter public class CreateOrderItemRequest { private UUID catalogId; private UUID variantId; private UUID serviceId; private UUID packageId; @NotNull @Min(1) @Max(99) private Integer quantity; private String note; }
