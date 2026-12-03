package com.scanaura.analytics.repository;
import com.scanaura.analytics.entity.BusinessAnalyticsEvent; import com.scanaura.analytics.enums.AnalyticsEventType;
import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.jpa.repository.Query; import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime; import java.util.List; import java.util.UUID;
public interface BusinessAnalyticsEventRepository extends JpaRepository<BusinessAnalyticsEvent,UUID> {
 @Query("select e.eventType, count(e) from BusinessAnalyticsEvent e where e.business.id=:businessId and e.createdAt>=:from and e.createdAt<:to group by e.eventType")
 List<Object[]> summarize(@Param("businessId") UUID businessId,@Param("from") LocalDateTime from,@Param("to") LocalDateTime to);
 long countByBusiness_IdAndEventTypeAndCreatedAtBetween(UUID businessId, AnalyticsEventType type, LocalDateTime from, LocalDateTime to);
}
