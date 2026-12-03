package com.scanaura.appointments.dto;
import lombok.Builder; import lombok.Getter; import java.time.LocalTime;
@Getter @Builder public class AvailableSlotResponse { private LocalTime startTime; private LocalTime endTime; private int remainingCapacity; }
