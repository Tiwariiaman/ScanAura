package com.scanaura.hotel.entity;

import com.scanaura.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity @Table(name="hotel_guest_documents", indexes=@Index(name="idx_hotel_guest_document_guest", columnList="reservation_guest_id"))
@Getter @Setter
public class HotelGuestDocument extends BaseEntity {
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="reservation_guest_id", nullable=false) private HotelReservationGuest guest;
    @Column(name="storage_key", nullable=false, unique=true, length=80) private String storageKey;
    @Column(name="original_filename", length=180) private String originalFilename;
    @Column(name="content_type", length=100) private String contentType;
    @Column(name="file_size", nullable=false) private Long fileSize;
}
