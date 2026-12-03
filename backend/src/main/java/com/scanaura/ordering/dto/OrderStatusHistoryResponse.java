package com.scanaura.ordering.dto;
import com.scanaura.ordering.enums.OrderStatus; import lombok.Builder; import lombok.Value; import java.time.LocalDateTime;
@Value @Builder public class OrderStatusHistoryResponse { OrderStatus status; String changedBy; String note; LocalDateTime createdAt; }
