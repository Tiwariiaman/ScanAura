package com.scanaura.services.repository;
import com.scanaura.business.entity.Business;
import com.scanaura.services.entity.ServiceOffering;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface ServiceOfferingRepository extends JpaRepository<ServiceOffering, UUID> {
    List<ServiceOffering> findByBusinessAndActiveTrueOrderByDisplayOrderAsc(Business business);
    List<ServiceOffering> findByBusinessOrderByDisplayOrderAsc(Business business);
    Optional<ServiceOffering> findByIdAndBusiness(UUID id, Business business);
    Optional<ServiceOffering> findByIdAndBusinessAndActiveTrueAndAvailableTrue(UUID id, Business business);
}
