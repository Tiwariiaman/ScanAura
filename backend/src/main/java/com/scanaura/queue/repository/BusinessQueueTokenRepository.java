package com.scanaura.queue.repository;

import com.scanaura.business.entity.Business;
import com.scanaura.queue.entity.BusinessQueueToken;
import com.scanaura.queue.enums.QueueTokenStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BusinessQueueTokenRepository extends JpaRepository<BusinessQueueToken, UUID> {
 List<BusinessQueueToken> findByBusinessAndOperatingDateOrderByTokenNumberAsc(Business business, LocalDate date);
 Optional<BusinessQueueToken> findByIdAndBusiness(UUID id, Business business);
 Optional<BusinessQueueToken> findByIdAndBusinessAndCustomerPhone(UUID id, Business business, String phone);
 Optional<BusinessQueueToken> findByTrackingCodeAndBusinessAndCustomerPhone(String trackingCode, Business business, String phone);
 long countByBusinessAndOperatingDateAndStatusIn(Business business, LocalDate date, Collection<QueueTokenStatus> statuses);
 Optional<BusinessQueueToken> findFirstByBusinessAndOperatingDateAndStatusOrderByTokenNumberAsc(Business business, LocalDate date, QueueTokenStatus status);
}
