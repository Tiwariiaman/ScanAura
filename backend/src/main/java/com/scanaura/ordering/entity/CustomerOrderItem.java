package com.scanaura.ordering.entity;
import com.scanaura.catalog.entity.Catalog; import com.scanaura.catalog.entity.CatalogVariant; import com.scanaura.services.entity.ServiceOffering; import com.scanaura.services.entity.ServicePackage; import com.scanaura.common.entity.BaseEntity;
import jakarta.persistence.*; import lombok.Getter; import lombok.Setter; import java.math.BigDecimal;
@Entity @Table(name="customer_order_items") @Getter @Setter
public class CustomerOrderItem extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="order_id",nullable=false) private CustomerOrder order;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="catalog_id") private Catalog catalog;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="catalog_variant_id") private CatalogVariant catalogVariant;
 @Column(name="variant_name_snapshot",length=80) private String variantName;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="service_id") private ServiceOffering service;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="service_package_id") private ServicePackage servicePackage;
 @Column(name="item_name_snapshot",nullable=false,length=180) private String itemName;
 @Column(nullable=false) private Integer quantity;
 @Column(name="unit_price",nullable=false,precision=12,scale=2) private BigDecimal unitPrice;
 @Column(name="line_total",nullable=false,precision=12,scale=2) private BigDecimal lineTotal;
 @Column(name="item_note",length=500) private String note;
}
