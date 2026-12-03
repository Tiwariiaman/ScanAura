package com.scanaura.analytics.entity;
import com.scanaura.business.entity.Business; import com.scanaura.common.entity.BaseEntity; import com.scanaura.analytics.enums.AnalyticsEventType;
import jakarta.persistence.*; import lombok.Getter; import lombok.Setter;
@Entity @Table(name="business_analytics_events",indexes={@Index(name="idx_analytics_business_created",columnList="business_id,created_at"),@Index(name="idx_analytics_business_type",columnList="business_id,event_type")})
@Getter @Setter
public class BusinessAnalyticsEvent extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="business_id",nullable=false) private Business business;
 @Enumerated(EnumType.STRING) @Column(name="event_type",nullable=false,length=40) private AnalyticsEventType eventType;
 @Column(name="subject_id",length=80) private String subjectId; @Column(name="source",length=80) private String source;
}
