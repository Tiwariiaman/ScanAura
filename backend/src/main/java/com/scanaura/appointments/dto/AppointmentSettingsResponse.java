package com.scanaura.appointments.dto;
import lombok.Builder; import lombok.Getter; import java.time.LocalTime; import java.util.UUID;
@Getter @Builder public class AppointmentSettingsResponse { private UUID id; private Integer dayOfWeek; private boolean enabled; private LocalTime openTime; private LocalTime closeTime; private LocalTime breakStart; private LocalTime breakEnd; private Integer slotDurationMinutes; private Integer maxPerSlot; }
