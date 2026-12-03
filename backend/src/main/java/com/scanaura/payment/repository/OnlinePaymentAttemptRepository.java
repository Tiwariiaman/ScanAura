package com.scanaura.payment.repository;

import com.scanaura.business.entity.Business;
import com.scanaura.ordering.entity.CustomerOrder;
import com.scanaura.payment.entity.OnlinePaymentAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OnlinePaymentAttemptRepository extends JpaRepository<OnlinePaymentAttempt, UUID> {
    List<OnlinePaymentAttempt> findByOrder_BusinessOrderByCreatedAtDesc(Business business);
    List<OnlinePaymentAttempt> findByOrderOrderByCreatedAtDesc(CustomerOrder order);
    Optional<OnlinePaymentAttempt> findByProviderPaymentId(String providerPaymentId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select a from OnlinePaymentAttempt a join fetch a.order o join fetch o.business where a.providerPaymentId = :providerPaymentId")
    Optional<OnlinePaymentAttempt> findByProviderPaymentIdForUpdate(@org.springframework.data.repository.query.Param("providerPaymentId") String providerPaymentId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select a from OnlinePaymentAttempt a join fetch a.order o join fetch o.business where a.id = :id")
    Optional<OnlinePaymentAttempt> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") UUID id);
    Optional<OnlinePaymentAttempt> findTopByOrderOrderByCreatedAtDesc(CustomerOrder order);
}
