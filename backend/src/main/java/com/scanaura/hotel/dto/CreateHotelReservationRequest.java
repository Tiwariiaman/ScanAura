package com.scanaura.hotel.dto;
import jakarta.validation.constraints.*; import java.time.LocalDate;
public record CreateHotelReservationRequest(@NotBlank @Size(max=80) String roomType,@NotBlank @Size(max=150) String guestName,@NotBlank @Size(max=30) String guestPhone,@Email @Size(max=254) String guestEmail,@NotNull LocalDate checkInDate,@NotNull LocalDate checkOutDate,@NotNull @Min(1) @Max(20) Integer guestCount,@Size(max=1000) String customerNotes) {}
