package com.scanaura.hotel.dto;
import com.scanaura.hotel.enums.HotelRoomStatus; import java.math.BigDecimal; import java.util.UUID;
public record HotelRoomResponse(UUID id,String roomNumber,String roomType,String floor,Integer capacity,Integer bedCount,BigDecimal pricePerNight,String amenities,String imageUrl,HotelRoomStatus status,Boolean active) {}
