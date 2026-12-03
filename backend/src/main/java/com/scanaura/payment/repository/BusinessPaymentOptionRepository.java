package com.scanaura.payment.repository;

import com.scanaura.business.entity.Business;
import com.scanaura.payment.entity.BusinessPaymentOption;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BusinessPaymentOptionRepository extends JpaRepository<BusinessPaymentOption, UUID> {
    List<BusinessPaymentOption> findByBusinessOrderByFulfilmentTypeAscPaymentMethodAsc(Business business);
    Optional<BusinessPaymentOption> findByBusinessAndFulfilmentTypeAndPaymentMethod(Business business, String fulfilmentType, String paymentMethod);
}
