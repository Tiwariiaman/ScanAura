package com.scanaura.hotel.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;

public record HotelSettingsRequest(@NotNull LocalTime checkInTime, @NotNull LocalTime checkOutTime, @NotNull Boolean requireGuestDocuments, @NotNull @Min(0) @Max(720) Integer earlyCheckInGraceMinutes, @NotNull @Min(0) @Max(720) Integer lateCheckOutGraceMinutes) {}
