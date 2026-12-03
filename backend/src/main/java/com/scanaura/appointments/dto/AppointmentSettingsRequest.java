package com.scanaura.appointments.dto;
import jakarta.validation.constraints.*; import lombok.Getter; import lombok.Setter; import java.time.LocalTime;
@Getter @Setter
public class AppointmentSettingsRequest {
 @Min(1) @Max(7) private Integer dayOfWeek;
 private boolean enabled;
 private LocalTime openTime; private LocalTime closeTime; private LocalTime breakStart; private LocalTime breakEnd;
 @NotNull @Min(5) @Max(240) private Integer slotDurationMinutes;
 @NotNull @Min(1) @Max(50) private Integer maxPerSlot;
}
