package com.scanaura.hotel.dto;
import java.time.LocalDateTime; import java.util.UUID;
public record HotelGuestResponse(UUID id,UUID reservationId,String name,String phone,String email,String roomNumber,LocalDateTime checkedInAt,LocalDateTime checkedOutAt) {}
