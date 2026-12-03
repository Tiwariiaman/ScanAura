package com.scanaura.hotel.dto;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
public record AssignHotelRoomRequest(@NotNull UUID roomId, String note) {}
