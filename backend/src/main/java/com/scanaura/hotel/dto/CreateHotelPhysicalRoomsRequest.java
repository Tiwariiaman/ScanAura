package com.scanaura.hotel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record CreateHotelPhysicalRoomsRequest(
        @NotNull UUID roomTypeId,
        @NotEmpty @Size(max = 100) List<@NotBlank @Size(max = 30) String> roomNumbers,
        @Size(max = 30) String floor) {
}
