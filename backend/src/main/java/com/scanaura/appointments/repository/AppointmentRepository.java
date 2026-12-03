package com.scanaura.appointments.repository;
import com.scanaura.appointments.entity.Appointment; import com.scanaura.appointments.enums.AppointmentStatus; import com.scanaura.business.entity.Business; import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.jpa.repository.Query; import org.springframework.data.repository.query.Param; import java.time.*; import java.util.*;
public interface AppointmentRepository extends JpaRepository<Appointment,UUID> {
 List<Appointment> findByBusinessAndAppointmentDateOrderByStartAtAsc(Business business,LocalDate date);
 List<Appointment> findTop200ByBusinessOrderByStartAtDesc(Business business);
 Optional<Appointment> findByIdAndBusiness(UUID id,Business business);
 Optional<Appointment> findByIdAndBusinessAndCustomerPhone(UUID id,Business business,String customerPhone);
 @Query("select count(a) from Appointment a where a.business=:business and a.startAt < :endAt and a.endAt > :startAt and a.status in :statuses")
 long countOverlapping(@Param("business") Business business,@Param("startAt") LocalDateTime startAt,@Param("endAt") LocalDateTime endAt,@Param("statuses") Collection<AppointmentStatus> statuses);
 @Query("select count(a) from Appointment a where a.business=:business and a.id<>:excludeId and a.startAt < :endAt and a.endAt > :startAt and a.status in :statuses")
 long countOverlappingExcept(@Param("business") Business business,@Param("startAt") LocalDateTime startAt,@Param("endAt") LocalDateTime endAt,@Param("statuses") Collection<AppointmentStatus> statuses,@Param("excludeId") UUID excludeId);
}
