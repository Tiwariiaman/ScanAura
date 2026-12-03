package com.scanaura.queue.entity;

import com.scanaura.business.entity.Business;
import com.scanaura.common.entity.BaseEntity;
import com.scanaura.queue.enums.QueueTokenStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Entity
@Table(name="business_queue_tokens", indexes={
 @Index(name="idx_queue_business_date_status", columnList="business_id, operating_date, status"),
 @Index(name="idx_queue_business_date_token", columnList="business_id, operating_date, token_number")
})
@Getter @Setter
public class BusinessQueueToken extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="business_id", nullable=false) private Business business;
 @Column(name="operating_date", nullable=false) private LocalDate operatingDate;
 @Column(name="token_number", nullable=false) private Integer tokenNumber;
 @Column(name="tracking_code", nullable=false, unique=true, length=40) private String trackingCode;
 @Column(name="customer_name", nullable=false, length=120) private String customerName;
 @Column(name="customer_phone", nullable=false, length=24) private String customerPhone;
 @Column(name="service_label", length=160) private String serviceLabel;
 @Column(name="customer_note", length=500) private String customerNote;
 @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private QueueTokenStatus status=QueueTokenStatus.WAITING;
 @Column(name="called_at") private java.time.LocalDateTime calledAt;
 @Column(name="serving_at") private java.time.LocalDateTime servingAt;
 @Column(name="completed_at") private java.time.LocalDateTime completedAt;
}
