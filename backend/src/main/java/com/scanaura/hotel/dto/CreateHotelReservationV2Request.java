package com.scanaura.hotel.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record CreateHotelReservationV2Request(
 @NotNull UUID roomTypeId, @NotNull LocalDate checkInDate, @NotNull LocalDate checkOutDate,
 @NotEmpty @Size(max=20) List<@Valid HotelReservationGuestRequest> guests,
 @Size(max=1000) String customerNotes) {}
