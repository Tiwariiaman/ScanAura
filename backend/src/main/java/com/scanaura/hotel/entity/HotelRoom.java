package com.scanaura.hotel.entity;

import com.scanaura.business.entity.Business;
import com.scanaura.common.entity.BaseEntity;
import com.scanaura.hotel.enums.HotelRoomStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Entity @Table(name="hotel_rooms", uniqueConstraints=@UniqueConstraint(name="uk_hotel_room_business_number", columnNames={"business_id","room_number"}))
@Getter @Setter
public class HotelRoom extends BaseEntity {
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="business_id", nullable=false) private Business business;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="room_type_id") private HotelRoomType category;
    @Column(name="room_number", nullable=false, length=30) private String roomNumber;
    @Column(name="room_type", nullable=false, length=80) private String roomType;
    @Column(name="floor_label", length=30) private String floor;
    @Column(nullable=false) private Integer capacity=2;
    @Column(name="bed_count", nullable=false) private Integer bedCount=1;
    @Column(name="price_per_night", nullable=false, precision=12, scale=2) private BigDecimal pricePerNight;
    @Column(length=1500) private String amenities;
    @Column(name="image_url", length=1000) private String imageUrl;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=24) private HotelRoomStatus status=HotelRoomStatus.AVAILABLE;
    @Column(nullable=false) private Boolean active=true;
}
