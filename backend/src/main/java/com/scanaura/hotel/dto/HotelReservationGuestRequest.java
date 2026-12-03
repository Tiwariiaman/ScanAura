package com.scanaura.hotel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record HotelReservationGuestRequest(@NotBlank @Size(max=150) String name, @Size(max=30) String phone, @NotBlank @Size(max=40) String documentType) {}
