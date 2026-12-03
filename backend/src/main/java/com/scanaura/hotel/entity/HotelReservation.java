package com.scanaura.hotel.entity;

import com.scanaura.business.entity.Business;
import com.scanaura.common.entity.BaseEntity;
import com.scanaura.hotel.enums.HotelReservationStatus;
import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.math.BigDecimal; import java.time.LocalDate; import java.time.LocalDateTime;

@Entity @Table(name="hotel_reservations", indexes={@Index(name="idx_hotel_res_business_dates",columnList="business_id,check_in_date,check_out_date"),@Index(name="idx_hotel_res_room_dates",columnList="room_id,check_in_date,check_out_date")})
@Getter @Setter
public class HotelReservation extends BaseEntity {
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="business_id",nullable=false) private Business business;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="room_id") private HotelRoom room;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="room_type_id") private HotelRoomType roomType;
    @Column(name="reference_code", nullable=false, unique=true, length=12) private String referenceCode;
    @Column(name="payment_method", length=30) private String paymentMethod = "PAY_AT_RECEPTION";
    @Column(name="payment_status", length=24) private String paymentStatus = "PENDING";
    @Column(name="guest_name",nullable=false,length=150) private String guestName;
    @Column(name="guest_phone",nullable=false,length=30) private String guestPhone;
    @Column(name="guest_email",length=254) private String guestEmail;
    @Column(name="check_in_date",nullable=false) private LocalDate checkInDate;
    @Column(name="check_out_date",nullable=false) private LocalDate checkOutDate;
    @Column(name="guest_count",nullable=false) private Integer guestCount;
    @Column(name="quoted_total",nullable=false,precision=12,scale=2) private BigDecimal quotedTotal;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=24) private HotelReservationStatus status=HotelReservationStatus.PENDING;
    @Column(length=1000) private String customerNotes;
    @Column(name="decision_note",length=1000) private String decisionNote;
    @Column(name="checked_in_at") private LocalDateTime checkedInAt;
    @Column(name="checked_out_at") private LocalDateTime checkedOutAt;

    @PrePersist
    void ensureReferenceCode() {
        if (referenceCode == null || referenceCode.isBlank()) {
            referenceCode = "HT-" + java.util.UUID.randomUUID().toString()
                    .replace("-", "").substring(0, 8).toUpperCase(java.util.Locale.ROOT);
        }
    }
}
