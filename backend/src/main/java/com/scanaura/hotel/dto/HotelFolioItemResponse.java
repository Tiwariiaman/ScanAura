package com.scanaura.hotel.dto;
import com.scanaura.hotel.enums.HotelFolioStatus; import java.math.BigDecimal; import java.time.LocalDateTime; import java.util.UUID;
public record HotelFolioItemResponse(UUID id,String description,BigDecimal amount,String referenceType,String referenceId,HotelFolioStatus status,LocalDateTime createdAt) {}
