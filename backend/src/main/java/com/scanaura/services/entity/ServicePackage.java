package com.scanaura.services.entity;
import com.scanaura.business.entity.Business; import com.scanaura.common.entity.BaseEntity;
import jakarta.persistence.*; import lombok.Getter; import lombok.Setter; import java.math.BigDecimal; import java.util.LinkedHashSet; import java.util.Set;
@Entity @Table(name="service_packages") @Getter @Setter
public class ServicePackage extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="business_id",nullable=false) private Business business;
 @Column(nullable=false,length=160) private String name; @Column(length=1500) private String description;
 @Column(name="original_price",precision=12,scale=2) private BigDecimal originalPrice; @Column(name="offer_price",precision=12,scale=2) private BigDecimal offerPrice;
 @Column(name="duration_minutes") private Integer durationMinutes; @Column(nullable=false) private Boolean active=true;
 @ManyToMany(fetch=FetchType.LAZY) @JoinTable(name="service_package_items",joinColumns=@JoinColumn(name="package_id"),inverseJoinColumns=@JoinColumn(name="service_id")) private Set<ServiceOffering> services=new LinkedHashSet<>();
}
