package com.scanaura.hotel.dto;
import jakarta.validation.constraints.*; import java.math.BigDecimal;
public record CreateHotelRoomRequest(@NotBlank @Size(max=30) String roomNumber,@NotBlank @Size(max=80) String roomType,@Size(max=30) String floor,@NotNull @Min(1) @Max(20) Integer capacity,@NotNull @Min(1) @Max(20) Integer bedCount,@NotNull @DecimalMin("0.01") BigDecimal pricePerNight,@Size(max=1500) String amenities,@Size(max=1000) String imageUrl) {}
