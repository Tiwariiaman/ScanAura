package com.scanaura.ordering.entity;
import com.scanaura.common.entity.BaseEntity; import com.scanaura.ordering.enums.OrderStatus; import jakarta.persistence.*; import lombok.Getter; import lombok.Setter;
@Entity @Table(name="order_status_history") @Getter @Setter
public class OrderStatusHistory extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="order_id",nullable=false) private CustomerOrder order;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private OrderStatus status;
 @Column(name="changed_by",length=120) private String changedBy;
 @Column(length=500) private String note;
}
