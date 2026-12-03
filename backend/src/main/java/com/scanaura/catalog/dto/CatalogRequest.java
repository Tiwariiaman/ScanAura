package com.scanaura.catalog.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.List;

@Getter
@Setter
public class CatalogRequest {

    private UUID categoryId;

    @jakarta.validation.Valid
    private List<CatalogVariantRequest> variants;

    @NotBlank(message = "Item name is required")
    private String name;

    private String description;

    // Optional: null means the business has not provided a price yet.
    @DecimalMin(
            value = "0.0",
            inclusive = false,
            message = "Price must be greater than zero when provided"
    )
    private BigDecimal price;

    @DecimalMin(value = "0.0", inclusive = false,
            message = "Original price must be greater than zero when provided")
    private BigDecimal originalPrice;

    @DecimalMin(value = "0.0", inclusive = false,
            message = "Offer price must be greater than zero when provided")
    private BigDecimal offerPrice;

    private String imageUrl;

    private String imagePublicId;

    private Boolean veg;

    private Boolean available = true;

    private Boolean active;

    private Boolean bestSeller = false;

    private Boolean recommended = false;

    private Integer displayOrder = 0;
}