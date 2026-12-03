package com.scanaura.hotel.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

public record CreateHotelRoomTypeRequest(
 @NotBlank @Size(max=100) String name, @Size(max=1200) String description,
 @NotBlank @Size(max=120) String bedConfiguration, @NotNull @Min(1) @Max(30) Integer capacity,
 @NotNull @Min(1) @Max(30) Integer bedCount, @NotNull @DecimalMin("0.01") BigDecimal pricePerNight,
 @Size(max=4) List<@NotBlank @Size(max=1000) String> images, @Size(max=30) List<@NotBlank @Size(max=100) String> facilities) {}
