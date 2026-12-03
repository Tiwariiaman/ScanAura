package com.scanaura.hotel.entity;

import com.scanaura.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity @Table(name="hotel_reservation_guests", indexes=@Index(name="idx_hotel_res_guest_reservation", columnList="reservation_id"))
@Getter @Setter
public class HotelReservationGuest extends BaseEntity {
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="reservation_id", nullable=false) private HotelReservation reservation;
    @Column(name="guest_name", nullable=false, length=150) private String name;
    @Column(name="guest_phone", length=30) private String phone;
    @Column(name="document_type", length=40) private String documentType;
    @Column(name="primary_guest", nullable=false) private Boolean primaryGuest = false;
    @Column(name="guest_order", nullable=false) private Integer guestOrder = 0;
}
