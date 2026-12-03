package com.scanaura.ordering.controller;
import com.scanaura.common.response.ApiResponse; import com.scanaura.ordering.dto.*; import com.scanaura.ordering.service.OrderService; import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.http.HttpStatus; import org.springframework.http.ResponseEntity; import org.springframework.web.bind.annotation.*; import java.util.List; import java.util.UUID;
@RestController @RequiredArgsConstructor
public class OrderController { private final OrderService service;
 @PostMapping("/api/public/q/{qrCode}/orders") public ResponseEntity<ApiResponse<OrderResponse>> place(@PathVariable String qrCode,@Valid @RequestBody CreateOrderRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,"Order placed successfully.",service.place(qrCode,r)));}
 @GetMapping("/api/public/q/{qrCode}/orders/track") public ResponseEntity<ApiResponse<OrderTrackingResponse>> lookup(@PathVariable String qrCode,@RequestParam String orderNumber,@RequestParam String phone){return ResponseEntity.ok(new ApiResponse<>(true,"Order fetched.",service.customerLookup(qrCode,orderNumber,phone)));}
 @PostMapping("/api/v1/orders") public ResponseEntity<ApiResponse<OrderResponse>> createForOwner(@Valid @RequestBody CreateOrderRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,"Order created by business owner.",service.placeForOwner(r)));}
 @GetMapping("/api/v1/orders") public ResponseEntity<ApiResponse<List<OrderResponse>>> businessOrders(){return ResponseEntity.ok(new ApiResponse<>(true,"Orders fetched.",service.businessOrders()));}
 @PatchMapping("/api/v1/orders/{id}/status") public ResponseEntity<ApiResponse<OrderResponse>> status(@PathVariable UUID id,@Valid @RequestBody UpdateOrderStatusRequest r){return ResponseEntity.ok(new ApiResponse<>(true,"Order status updated.",service.updateStatus(id,r)));}
}
