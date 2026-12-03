package com.scanaura.queue.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter; import lombok.Setter;
@Getter @Setter
public class CreateQueueTokenRequest {
 @NotBlank @Size(max=120) private String customerName;
 @NotBlank @Size(max=24) private String customerPhone;
 @Size(max=160) private String serviceLabel;
 @Size(max=500) private String customerNote;
}
