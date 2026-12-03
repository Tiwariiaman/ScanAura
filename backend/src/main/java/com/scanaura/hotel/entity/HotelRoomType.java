package com.scanaura.hotel.entity;

import com.scanaura.business.entity.Business;
import com.scanaura.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity @Table(name = "hotel_room_types", uniqueConstraints = @UniqueConstraint(name = "uk_hotel_room_type_name", columnNames = {"business_id", "name"}))
@Getter @Setter
public class HotelRoomType extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "business_id", nullable = false)
    private Business business;
    @Column(nullable = false, length = 100) private String name;
    @Column(length = 1200) private String description;
    @Column(name = "bed_configuration", nullable = false, length = 120) private String bedConfiguration;
    @Column(nullable = false) private Integer capacity;
    @Column(name = "bed_count", nullable = false) private Integer bedCount;
    @Column(name = "price_per_night", nullable = false, precision = 12, scale = 2) private BigDecimal pricePerNight;
    @ElementCollection @CollectionTable(name = "hotel_room_type_images", joinColumns = @JoinColumn(name = "room_type_id"))
    @OrderColumn(name = "display_order") @Column(name = "image_url", nullable = false, length = 1000)
    private List<String> images = new ArrayList<>();
    @ElementCollection @CollectionTable(name = "hotel_room_type_facilities", joinColumns = @JoinColumn(name = "room_type_id"))
    @Column(name = "facility", nullable = false, length = 100)
    private List<String> facilities = new ArrayList<>();
    @Column(nullable = false) private Boolean active = true;
}
