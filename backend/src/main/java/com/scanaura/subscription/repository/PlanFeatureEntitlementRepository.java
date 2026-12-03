package com.scanaura.subscription.repository;
import com.scanaura.subscription.entity.PlanFeatureEntitlement; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional; import java.util.UUID;
public interface PlanFeatureEntitlementRepository extends JpaRepository<PlanFeatureEntitlement,UUID> { Optional<PlanFeatureEntitlement> findByPlan_IdAndFeatureKey(UUID planId,String featureKey); }
