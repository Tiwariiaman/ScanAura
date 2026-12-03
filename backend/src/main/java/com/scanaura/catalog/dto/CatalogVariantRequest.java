package com.scanaura.catalog.dto;
import jakarta.validation.constraints.*; import lombok.Getter; import lombok.Setter;
import java.math.BigDecimal;
@Getter @Setter public class CatalogVariantRequest {
 @NotBlank @Size(max=80) private String name;
 private BigDecimal price; // legacy client compatibility
 @DecimalMin(value="0.0",inclusive=false) private BigDecimal originalPrice;
 @DecimalMin(value="0.0",inclusive=false) private BigDecimal offerPrice;
 private Boolean active=true; private Integer displayOrder=0;
}
