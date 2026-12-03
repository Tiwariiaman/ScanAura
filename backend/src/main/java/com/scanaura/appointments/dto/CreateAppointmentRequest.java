package com.scanaura.appointments.dto;
import jakarta.validation.constraints.*; import lombok.Getter; import lombok.Setter; import java.time.LocalDate; import java.time.LocalTime; import java.util.UUID;
@Getter @Setter
public class CreateAppointmentRequest {
 @NotNull private UUID serviceId; @NotBlank @Size(max=120) private String customerName; @NotBlank @Size(max=24) private String customerPhone;
 @Email @Size(max=180) private String customerEmail; @NotNull private LocalDate date; @NotNull private LocalTime startTime; @Size(max=800) private String note;
}
