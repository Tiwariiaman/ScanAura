package com.scanaura.hotel.entity;
import com.scanaura.common.entity.BaseEntity; import com.scanaura.hotel.enums.HotelFolioStatus;
import jakarta.persistence.*; import lombok.Getter; import lombok.Setter; import java.math.BigDecimal;
@Entity @Table(name="hotel_folio_items",indexes=@Index(name="idx_hotel_folio_guest",columnList="guest_id,created_at"))
@Getter @Setter
public class HotelFolioItem extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="guest_id",nullable=false) private HotelGuest guest;
 @Column(nullable=false,length=160) private String description; @Column(nullable=false,precision=12,scale=2) private BigDecimal amount;
 @Column(name="reference_type",length=40) private String referenceType; @Column(name="reference_id",length=80) private String referenceId;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=16) private HotelFolioStatus status=HotelFolioStatus.OPEN;
}
