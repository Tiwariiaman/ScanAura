package com.scanaura.ordering.dto;
import com.scanaura.ordering.enums.OrderStatus; import jakarta.validation.constraints.NotNull; import jakarta.validation.constraints.Size; import lombok.Getter; import lombok.Setter;
@Getter @Setter public class UpdateOrderStatusRequest { @NotNull private OrderStatus status; @Size(max=500) private String note; }
