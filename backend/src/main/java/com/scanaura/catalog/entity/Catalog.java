package com.scanaura.catalog.entity;

import com.scanaura.business.entity.Business;
import com.scanaura.category.entity.Category;
import com.scanaura.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "catalogs")
@Getter
@Setter
public class Catalog extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    /** Legacy effective price column retained for older API clients. */
    @Column(nullable = true, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "original_price", precision = 10, scale = 2)
    private BigDecimal originalPrice;

    @Column(name = "offer_price", precision = 10, scale = 2)
    private BigDecimal offerPrice;

    private String imageUrl;

    @Column(length = 500)
    private String imagePublicId;

    @Column
    private Boolean veg;

    @Column(nullable = false)
    private Boolean available = true;

    @Column(nullable = false)
    private Integer displayOrder = 0;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(nullable = false)
    private Boolean bestSeller = false;

    @Column(nullable = false)
    private Boolean recommended = false;

    @OneToMany(mappedBy = "catalog", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder ASC, name ASC")
    private List<CatalogVariant> variants = new ArrayList<>();

    public void replaceVariants(List<CatalogVariant> values) {
        variants.clear();
        if (values != null) {
            for (CatalogVariant value : values) {
                value.setCatalog(this);
                variants.add(value);
            }
        }
    }
}