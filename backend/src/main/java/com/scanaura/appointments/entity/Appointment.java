package com.scanaura.appointments.entity;
import com.scanaura.business.entity.Business; import com.scanaura.common.entity.BaseEntity; import com.scanaura.services.entity.ServiceOffering; import com.scanaura.appointments.enums.AppointmentStatus; import jakarta.persistence.*; import lombok.Getter; import lombok.Setter; import java.time.*;
@Entity @Table(name="appointments",indexes={@Index(name="idx_appointment_business_start",columnList="business_id, start_at"),@Index(name="idx_appointment_customer_phone",columnList="customer_phone")}) @Getter @Setter
public class Appointment extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="business_id",nullable=false) private Business business;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="service_id",nullable=false) private ServiceOffering service;
 @Column(name="reference_code",nullable=false,unique=true,length=16) private String referenceCode;
 @Column(name="customer_name",nullable=false,length=120) private String customerName;
 @Column(name="customer_phone",nullable=false,length=24) private String customerPhone;
 @Column(name="customer_email",length=180) private String customerEmail;
 @Column(name="appointment_date",nullable=false) private LocalDate appointmentDate;
 @Column(name="start_at",nullable=false) private LocalDateTime startAt;
 @Column(name="end_at",nullable=false) private LocalDateTime endAt;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private AppointmentStatus status=AppointmentStatus.PENDING;
 @Column(name="customer_note",length=800) private String customerNote;
 @Column(name="owner_note",length=800) private String ownerNote;
 @Column(name="reschedule_reason",length=500) private String rescheduleReason;
}
