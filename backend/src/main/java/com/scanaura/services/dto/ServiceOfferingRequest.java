package com.scanaura.services.dto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Getter; import lombok.Setter;
import java.math.BigDecimal; import java.util.UUID;
@Getter @Setter
public class ServiceOfferingRequest {
    private UUID categoryId;
    @NotBlank private String name;
    private String description;
    @DecimalMin(value="0.0", inclusive=false) private BigDecimal originalPrice;
    @DecimalMin(value="0.0", inclusive=false) private BigDecimal offerPrice;
    @Positive private Integer durationMinutes;
    private String imageUrl;
    private String imagePublicId;
    private Boolean available = true;
    private Boolean active = true;
    private Integer displayOrder = 0;
}
