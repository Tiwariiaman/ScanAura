package com.scanaura.ordering.entity;
import com.scanaura.business.entity.Business; import com.scanaura.common.entity.BaseEntity; import com.scanaura.ordering.enums.*;
import jakarta.persistence.*; import lombok.Getter; import lombok.Setter; import java.math.BigDecimal; import java.util.ArrayList; import java.util.List;
@Entity @Table(name="customer_orders", indexes={@Index(name="idx_order_business_created",columnList="business_id, created_at"),@Index(name="idx_order_customer_phone",columnList="customer_phone")}) @Getter @Setter
public class CustomerOrder extends BaseEntity {
 @Column(name="order_number",nullable=false,unique=true,length=32) private String orderNumber;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="business_id",nullable=false) private Business business;
 @Column(name="customer_name",nullable=false,length=120) private String customerName;
 @Column(name="customer_phone",nullable=false,length=24) private String customerPhone;
 @Column(name="customer_email",length=180) private String customerEmail;
 @Enumerated(EnumType.STRING) @Column(name="fulfilment_type",nullable=false,length=30) private FulfilmentType fulfilmentType;
 @Enumerated(EnumType.STRING) @Column(name="payment_method",nullable=false,length=30) private PaymentMethod paymentMethod;
 @Enumerated(EnumType.STRING) @Column(name="payment_status",nullable=false,length=20) private PaymentStatus paymentStatus=PaymentStatus.PENDING;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private OrderStatus status=OrderStatus.PENDING;
 @Column(name="table_number",length=30) private String tableNumber; @Column(name="room_number",length=30) private String roomNumber;
 @Column(length=1000) private String deliveryAddress; @Column(length=1000) private String customerNote; @Column(length=500) private String cancellationReason;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal subtotal=BigDecimal.ZERO;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal additionalCharges=BigDecimal.ZERO;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal grandTotal=BigDecimal.ZERO;
 @OneToMany(mappedBy="order",cascade=CascadeType.ALL,orphanRemoval=true) private List<CustomerOrderItem> items=new ArrayList<>();
 public void addItem(CustomerOrderItem item){items.add(item);item.setOrder(this);}
}
