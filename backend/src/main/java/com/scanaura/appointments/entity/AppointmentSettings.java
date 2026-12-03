package com.scanaura.appointments.entity;
import com.scanaura.business.entity.Business; import com.scanaura.common.entity.BaseEntity; import jakarta.persistence.*; import lombok.Getter; import lombok.Setter; import java.time.DayOfWeek; import java.time.LocalTime;
@Entity @Table(name="appointment_settings", uniqueConstraints=@UniqueConstraint(name="uk_appointment_business_day",columnNames={"business_id","day_of_week"})) @Getter @Setter
public class AppointmentSettings extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="business_id",nullable=false) private Business business;
 @Column(name="day_of_week",nullable=false) private Integer dayOfWeek;
 @Column(nullable=false) private boolean enabled=false;
 @Column(name="open_time") private LocalTime openTime;
 @Column(name="close_time") private LocalTime closeTime;
 @Column(name="break_start") private LocalTime breakStart;
 @Column(name="break_end") private LocalTime breakEnd;
 @Column(name="slot_duration_minutes",nullable=false) private Integer slotDurationMinutes=30;
 @Column(name="max_per_slot",nullable=false) private Integer maxPerSlot=1;
}
