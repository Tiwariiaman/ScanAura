package com.scanaura.payment.entity;

import com.scanaura.business.entity.Business;
import com.scanaura.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "business_payment_options", uniqueConstraints = @UniqueConstraint(
        name = "uk_business_payment_option", columnNames = {"business_id", "fulfilment_type", "payment_method"}))
@Getter @Setter
public class BusinessPaymentOption extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    @Column(name = "fulfilment_type", nullable = false, length = 30)
    private String fulfilmentType;

    @Column(name = "payment_method", nullable = false, length = 30)
    private String paymentMethod;

    @Column(nullable = false)
    private boolean enabled;
}
