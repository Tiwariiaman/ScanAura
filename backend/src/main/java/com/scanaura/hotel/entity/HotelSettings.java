package com.scanaura.hotel.entity;

import com.scanaura.business.entity.Business;
import com.scanaura.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalTime;

@Entity @Table(name="hotel_settings", uniqueConstraints=@UniqueConstraint(name="uk_hotel_settings_business", columnNames="business_id"))
@Getter @Setter
public class HotelSettings extends BaseEntity {
    @OneToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="business_id", nullable=false, unique=true) private Business business;
    @Column(name="check_in_time", nullable=false) private LocalTime checkInTime = LocalTime.NOON;
    @Column(name="check_out_time", nullable=false) private LocalTime checkOutTime = LocalTime.of(11,0);
    @Column(name="early_check_in_grace_minutes", nullable=false) private Integer earlyCheckInGraceMinutes = 0;
    @Column(name="late_check_out_grace_minutes", nullable=false) private Integer lateCheckOutGraceMinutes = 0;
    @Column(name="require_guest_documents", nullable=false) private Boolean requireGuestDocuments = true;
    @Column(name="active", nullable=false) private Boolean active = true;
}
