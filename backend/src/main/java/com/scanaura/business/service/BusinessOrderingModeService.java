package com.scanaura.business.service;

import com.scanaura.business.entity.Business;
import com.scanaura.business.repository.BusinessRepository;
import com.scanaura.common.enums.OrderingMode;
import com.scanaura.common.exception.BusinessException;
import com.scanaura.common.util.SecurityUtil;
import com.scanaura.subscription.service.PlanFeatureAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BusinessOrderingModeService {
    private final BusinessRepository businessRepository;
    private final PlanFeatureAccessService featureAccess;

    @Transactional
    public void updateCurrentBusiness(OrderingMode requestedMode) {
        if (requestedMode == null) {
            throw new BusinessException("Select a valid ordering mode.");
        }

        Business business = businessRepository.findByOwner(SecurityUtil.getCurrentUser())
                .orElseThrow(() -> new BusinessException("Business not found."));

        if (business.getBusinessType() == com.scanaura.common.enums.BusinessType.HOTEL) {
            if (requestedMode != OrderingMode.FULL_ORDERING) {
                throw new BusinessException("Hotel customer workflows are managed by the Hotel Operations module, not the product ordering mode.");
            }
            featureAccess.requireBusinessFeature(business, "HOTEL_OPERATIONS");
        } else if (requestedMode == OrderingMode.FULL_ORDERING) {
                if (!BusinessTypePolicy.supportsRetailFulfilment(business.getBusinessType())
                        && business.getBusinessType() != com.scanaura.common.enums.BusinessType.FOOD) {
                    throw new BusinessException("Full product ordering is not available for this business type. Use its dedicated operations module or WhatsApp.");
                }
                featureAccess.requireBusinessFeature(business, "FULL_ORDERING");
        } else if (business.getWhatsapp() == null || business.getWhatsapp().isBlank()) {
            throw new BusinessException("Add a WhatsApp number before enabling WhatsApp ordering.");
        }

        business.setOrderingMode(requestedMode);
        businessRepository.save(business);
    }
}
