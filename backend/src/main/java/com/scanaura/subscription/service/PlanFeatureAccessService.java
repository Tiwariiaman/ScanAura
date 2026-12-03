package com.scanaura.subscription.service;

import com.scanaura.business.entity.Business;
import com.scanaura.business.repository.BusinessRepository;
import com.scanaura.common.enums.BusinessType;
import com.scanaura.common.exception.BusinessException;
import com.scanaura.common.util.SecurityUtil;
import com.scanaura.subscription.entity.Subscription;
import com.scanaura.subscription.repository.PlanFeatureEntitlementRepository;
import com.scanaura.subscription.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class PlanFeatureAccessService {
    private final BusinessRepository businessRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final PlanFeatureEntitlementRepository entitlementRepository;

    @Transactional(readOnly = true)
    public Business requireCurrentBusinessType(BusinessType expected) {
        Business business = businessRepository.findByOwner(SecurityUtil.getCurrentUser())
                .orElseThrow(() -> new BusinessException("Business not found."));
        requireBusinessType(business, expected);
        return business;
    }

    public void requireBusinessType(Business business, BusinessType expected) {
        if (business == null || business.getBusinessType() != expected) {
            throw new BusinessException("This feature is not available for your business type.");
        }
    }

    @Transactional(readOnly = true)
    public void requireCurrentBusinessFeature(String featureKey) {
        Business business = businessRepository.findByOwner(SecurityUtil.getCurrentUser())
                .orElseThrow(() -> new BusinessException("Business not found."));
        requireBusinessFeature(business, featureKey);
    }

    @Transactional(readOnly = true)
    public boolean hasBusinessFeature(Business business, String featureKey) {
        if (business == null || featureKey == null || featureKey.isBlank()) {
            return false;
        }
        Subscription subscription = subscriptionRepository.findByBusiness(business).orElse(null);
        if (subscription == null || subscription.getPlan() == null
                || subscription.getStatus() == null
                || !(subscription.getStatus().name().equals("ACTIVE")
                    || subscription.getStatus().name().equals("TRIAL"))
                || subscription.getEndDate() == null
                || subscription.getEndDate().isBefore(LocalDate.now())) {
            return false;
        }
        String key = featureKey.trim().toUpperCase(Locale.ROOT);
        return entitlementRepository
                .findByPlan_IdAndFeatureKey(subscription.getPlan().getId(), key)
                .map(e -> Boolean.TRUE.equals(e.getEnabled()))
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public void requireBusinessFeature(Business business, String featureKey) {
        if (business == null || featureKey == null || featureKey.isBlank()) {
            throw new IllegalArgumentException("Business and featureKey are required.");
        }
        Subscription subscription = subscriptionRepository.findByBusiness(business)
                .orElseThrow(() -> new BusinessException("No subscription found."));
        if (subscription.getStatus() == null
                || !(subscription.getStatus().name().equals("ACTIVE")
                    || subscription.getStatus().name().equals("TRIAL"))
                || subscription.getEndDate() == null
                || subscription.getEndDate().isBefore(LocalDate.now())) {
            throw new BusinessException("Your subscription is inactive or expired.");
        }
        if (!hasBusinessFeature(business, featureKey)) {
            throw new BusinessException("Your current subscription plan does not include this feature.");
        }
    }

    public void requirePlanCompatible(Business business, com.scanaura.subscription.entity.Plan plan,
                                      com.scanaura.common.enums.BillingCycle cycle) {
        if (business == null || plan == null || cycle == null) {
            throw new BusinessException("Business, plan and billing cycle are required.");
        }
        boolean hotelPro = "HOTEL PRO".equalsIgnoreCase(plan.getName());
        if (business.getBusinessType() == BusinessType.HOTEL && !hotelPro) {
            throw new BusinessException("Hotel businesses can subscribe only to Hotel Pro.");
        }
        if (hotelPro && (business.getBusinessType() != BusinessType.HOTEL
                || cycle != com.scanaura.common.enums.BillingCycle.YEARLY)) {
            throw new BusinessException("Hotel Pro is available only to hotel businesses on a yearly billing cycle.");
        }
        if (hotelPro && plan.getBusinessTypeScope() != BusinessType.HOTEL) {
            throw new BusinessException("Hotel Pro must be configured with HOTEL business scope.");
        }
        if (plan.getBusinessTypeScope() != null
                && plan.getBusinessTypeScope() != business.getBusinessType()) {
            throw new BusinessException("This subscription plan is not available for this business type.");
        }
    }
}
