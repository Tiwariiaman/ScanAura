package com.scanaura.services.entity;

import com.scanaura.business.entity.Business;
import com.scanaura.category.entity.Category;
import com.scanaura.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@Table(name = "service_offerings", indexes = {
        @Index(name = "idx_service_business_active", columnList = "business_id, active")
})
@Getter @Setter
public class ServiceOffering extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(nullable = false, length = 160)
    private String name;
    @Column(length = 1500)
    private String description;
    @Column(name = "original_price", precision = 12, scale = 2)
    private BigDecimal originalPrice;
    @Column(name = "offer_price", precision = 12, scale = 2)
    private BigDecimal offerPrice;
    @Column(name = "duration_minutes")
    private Integer durationMinutes;
    @Column(name = "image_url", length = 1000)
    private String imageUrl;
    @Column(name = "image_public_id", length = 500)
    private String imagePublicId;
    @Column(nullable = false)
    private Boolean available = true;
    @Column(nullable = false)
    private Boolean active = true;
    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;
}
