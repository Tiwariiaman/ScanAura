package com.scanaura.ordering.repository;

import com.scanaura.business.entity.Business;
import com.scanaura.ordering.entity.CustomerOrder;
import com.scanaura.ordering.enums.OrderStatus;
import com.scanaura.ordering.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, UUID> {
    List<CustomerOrder> findTop100ByBusinessOrderByCreatedAtDesc(Business business);
    Optional<CustomerOrder> findByIdAndBusiness(UUID id, Business business);
    Optional<CustomerOrder> findByIdAndBusinessAndCustomerPhone(UUID id, Business business, String customerPhone);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from CustomerOrder o join fetch o.business where o.id = :id and o.business = :business and o.customerPhone = :customerPhone")
    Optional<CustomerOrder> findByIdAndBusinessAndCustomerPhoneForUpdate(
            @Param("id") UUID id, @Param("business") Business business, @Param("customerPhone") String customerPhone);
    Optional<CustomerOrder> findByOrderNumberAndCustomerPhone(String orderNumber, String customerPhone);
    Optional<CustomerOrder> findByBusinessAndOrderNumberAndCustomerPhone(Business business, String orderNumber, String customerPhone);
    List<CustomerOrder> findTop100ByBusinessAndCustomerPhoneOrderByCreatedAtDesc(Business business, String customerPhone);
    long countByBusinessAndStatus(Business business, OrderStatus status);
    long countByBusiness(Business business);

    @Query("select sum(o.grandTotal) from CustomerOrder o where o.business = :business and o.status not in :excluded")
    BigDecimal sumValidOrderAmount(@Param("business") Business business, @Param("excluded") Collection<OrderStatus> excluded);

    @Query("select sum(o.grandTotal) from CustomerOrder o where o.business = :business and o.status not in :excluded and o.paymentStatus = :paymentStatus")
    BigDecimal sumAmountByPaymentStatus(@Param("business") Business business, @Param("excluded") Collection<OrderStatus> excluded, @Param("paymentStatus") PaymentStatus paymentStatus);
}
