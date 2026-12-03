package com.scanaura.hotel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record CreateHotelPhysicalRoomRequest(@NotBlank @Size(max=30) String roomNumber, @NotNull UUID roomTypeId, @Size(max=30) String floor) {}
