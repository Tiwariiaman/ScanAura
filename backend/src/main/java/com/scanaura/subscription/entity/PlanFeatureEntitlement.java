package com.scanaura.subscription.entity;
import com.scanaura.common.entity.BaseEntity; import jakarta.persistence.*; import lombok.Getter; import lombok.Setter;
@Entity @Table(name="plan_feature_entitlements",uniqueConstraints=@UniqueConstraint(name="uk_plan_feature_entitlement",columnNames={"plan_id","feature_key"}))
@Getter @Setter public class PlanFeatureEntitlement extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="plan_id",nullable=false) private Plan plan;
 @Column(name="feature_key",nullable=false,length=80) private String featureKey;
 @Column(nullable=false) private Boolean enabled=false;
 @Column(name="usage_limit") private Integer usageLimit;
}
