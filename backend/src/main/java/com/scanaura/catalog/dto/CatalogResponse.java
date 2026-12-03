package com.scanaura.catalog.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CatalogResponse {

    private UUID id;

    private UUID categoryId;

    private String categoryName;

    private String name;

    private String description;

    /** Effective price (offer price when present, otherwise original price). */
    private BigDecimal price;

    private BigDecimal originalPrice;

    private BigDecimal offerPrice;

    private BigDecimal discountPercentage;

    private String imageUrl;

    private String imagePublicId;

    private Boolean veg;

    private Boolean available;

    private Boolean bestSeller;

    private Boolean recommended;

    private Integer displayOrder;

    private Boolean active;

    private List<CatalogVariantResponse> variants;
}