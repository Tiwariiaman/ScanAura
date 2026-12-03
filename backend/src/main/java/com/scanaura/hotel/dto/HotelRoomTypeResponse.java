package com.scanaura.hotel.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record HotelRoomTypeResponse(UUID id, String name, String description, String bedConfiguration, Integer capacity, Integer bedCount, BigDecimal pricePerNight, List<String> images, List<String> facilities, long availableRooms) {}
