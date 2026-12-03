package com.scanaura.hotel.entity;
import com.scanaura.business.entity.Business; import com.scanaura.common.entity.BaseEntity;
import jakarta.persistence.*; import lombok.Getter; import lombok.Setter; import java.time.LocalDateTime;
@Entity @Table(name="hotel_guests", indexes=@Index(name="idx_hotel_guest_business_phone",columnList="business_id,phone"))
@Getter @Setter
public class HotelGuest extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="business_id",nullable=false) private Business business;
 @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="reservation_id",nullable=false,unique=true) private HotelReservation reservation;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="room_id",nullable=false) private HotelRoom room;
 @Column(nullable=false,length=150) private String name; @Column(nullable=false,length=30) private String phone;
 @Column(length=254) private String email; @Column(name="identity_reference_hash",length=255) private String identityReferenceHash;
 @Column(name="checked_in_at",nullable=false) private LocalDateTime checkedInAt; @Column(name="checked_out_at") private LocalDateTime checkedOutAt;
}
