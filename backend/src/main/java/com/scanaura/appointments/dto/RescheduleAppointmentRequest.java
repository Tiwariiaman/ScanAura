package com.scanaura.appointments.dto;
import jakarta.validation.constraints.NotNull; import jakarta.validation.constraints.Size; import lombok.Getter; import lombok.Setter; import java.time.LocalDate; import java.time.LocalTime;
@Getter @Setter public class RescheduleAppointmentRequest { @NotNull private LocalDate date; @NotNull private LocalTime startTime; @Size(max=500) private String reason; }
