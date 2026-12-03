package com.scanaura.catalog.entity;
import com.scanaura.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.math.BigDecimal;
@Entity @Table(name="catalog_variants") @Getter @Setter
public class CatalogVariant extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="catalog_id",nullable=false)
 private Catalog catalog;
 @Column(nullable=false,length=80) private String name;
 @Column(name="original_price",nullable=false,precision=10,scale=2) private BigDecimal originalPrice;
 @Column(name="offer_price",precision=10,scale=2) private BigDecimal offerPrice;
 /** Legacy price field retained for older clients. */
 @Column(nullable=false,precision=10,scale=2) private BigDecimal price;
 public BigDecimal getEffectivePrice() { return offerPrice != null ? offerPrice : originalPrice != null ? originalPrice : price; }
 @Column(nullable=false) private Boolean active=true;
 @Column(name="display_order",nullable=false) private Integer displayOrder=0;
}
