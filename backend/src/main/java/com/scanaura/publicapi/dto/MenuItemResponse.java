package com.scanaura.publicapi.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemResponse {

    private String id;

    private String name;

    private String description;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private BigDecimal offerPrice;

    private BigDecimal discountPercentage;

    private String imageUrl;

    private Boolean veg;

    private Boolean available;

    private Boolean bestSeller;

    private Boolean recommended;

    private List<com.scanaura.catalog.dto.CatalogVariantResponse> variants;

}