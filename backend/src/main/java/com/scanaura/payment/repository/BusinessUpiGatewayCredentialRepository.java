package com.scanaura.payment.repository;

import com.scanaura.business.entity.Business;
import com.scanaura.payment.entity.BusinessUpiGatewayCredential;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface BusinessUpiGatewayCredentialRepository extends JpaRepository<BusinessUpiGatewayCredential, UUID> {
    Optional<BusinessUpiGatewayCredential> findByBusiness(Business business);
}
