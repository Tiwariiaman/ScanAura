package com.scanaura.ordering.service;
import com.scanaura.ordering.dto.*; import com.scanaura.ordering.enums.OrderStatus; import java.util.List; import java.util.UUID;
public interface OrderService { OrderResponse place(String qrCode,CreateOrderRequest request); OrderResponse placeForOwner(CreateOrderRequest request); List<OrderResponse> businessOrders(); OrderResponse updateStatus(UUID id,UpdateOrderStatusRequest request); OrderTrackingResponse customerLookup(String qrCode,String orderNumber,String phone); }
