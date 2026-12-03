package com.scanaura.ordering.dto;
import com.scanaura.ordering.enums.*; import jakarta.validation.Valid; import jakarta.validation.constraints.*; import lombok.Getter; import lombok.Setter; import java.util.List;
@Getter @Setter public class CreateOrderRequest {
 @NotBlank @Size(max=120) private String customerName; @NotBlank @Pattern(regexp="^[+0-9() -]{7,24}$") private String customerPhone; @Email @Size(max=180) private String customerEmail;
 @NotNull private FulfilmentType fulfilmentType; @NotNull private PaymentMethod paymentMethod;
 @Size(max=30) private String tableNumber; @Size(max=30) private String roomNumber; @Size(max=1000) private String deliveryAddress; @Size(max=1000) private String customerNote;
 @NotEmpty @Size(max=40) private List<@Valid CreateOrderItemRequest> items;
}
