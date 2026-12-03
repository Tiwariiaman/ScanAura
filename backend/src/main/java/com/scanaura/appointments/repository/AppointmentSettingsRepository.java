package com.scanaura.appointments.repository;
import com.scanaura.appointments.entity.AppointmentSettings; import com.scanaura.business.entity.Business; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import jakarta.persistence.LockModeType; import java.util.*;
public interface AppointmentSettingsRepository extends JpaRepository<AppointmentSettings,UUID> {
 List<AppointmentSettings> findByBusinessOrderByDayOfWeekAsc(Business business);
 Optional<AppointmentSettings> findByBusinessAndDayOfWeek(Business business,Integer dayOfWeek);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select s from AppointmentSettings s where s.business=:business and s.dayOfWeek=:day") Optional<AppointmentSettings> lockByBusinessAndDay(@Param("business") Business business,@Param("day") Integer day);
}
