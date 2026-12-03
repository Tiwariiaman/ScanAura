package com.scanaura.hotel.entity;
import com.scanaura.common.entity.BaseEntity; import jakarta.persistence.*; import lombok.Getter; import lombok.Setter; import java.math.BigDecimal; import java.time.LocalDateTime;
@Entity @Table(name="hotel_folio_payments") @Getter @Setter
public class HotelFolioPayment extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="guest_id",nullable=false) private HotelGuest guest;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal amount;
 @Column(name="payment_method",nullable=false,length=30) private String paymentMethod;
 @Column(name="reference",length=120) private String reference;
 @Column(name="received_at",nullable=false) private LocalDateTime receivedAt;
}
