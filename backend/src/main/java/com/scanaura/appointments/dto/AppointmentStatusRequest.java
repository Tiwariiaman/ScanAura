package com.scanaura.appointments.dto;
import com.scanaura.appointments.enums.AppointmentStatus; import jakarta.validation.constraints.NotNull; import lombok.Getter; import lombok.Setter;
@Getter @Setter public class AppointmentStatusRequest { @NotNull private AppointmentStatus status; private String ownerNote; }
