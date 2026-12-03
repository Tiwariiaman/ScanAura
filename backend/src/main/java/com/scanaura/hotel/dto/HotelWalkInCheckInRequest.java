package com.scanaura.hotel.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.UUID;

public record HotelWalkInCheckInRequest(
        @NotNull UUID roomId,
        @NotBlank @Size(max=150) String guestName,
        @NotBlank @Pattern(regexp="^[+0-9() -]{7,30}$") String guestPhone,
        @Email @Size(max=254) String guestEmail,
        @NotNull LocalDate checkOutDate,
        @NotNull @Min(1) @Max(20) Integer guestCount,
        @Size(max=1000) String customerNotes
) {}
