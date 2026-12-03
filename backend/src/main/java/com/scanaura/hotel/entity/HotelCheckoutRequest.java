package com.scanaura.hotel.entity;

import com.scanaura.common.entity.BaseEntity;
import com.scanaura.hotel.enums.HotelCheckoutRequestStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity @Table(name="hotel_checkout_requests", indexes=@Index(name="idx_hotel_checkout_status", columnList="status,created_at"))
@Getter @Setter
public class HotelCheckoutRequest extends BaseEntity {
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="reservation_id", nullable=false) private HotelReservation reservation;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private HotelCheckoutRequestStatus status = HotelCheckoutRequestStatus.PENDING;
    @Column(name="requested_at", nullable=false) private LocalDateTime requestedAt;
    @Column(name="decided_at") private LocalDateTime decidedAt;
    @Column(name="owner_note", length=1000) private String ownerNote;
}
