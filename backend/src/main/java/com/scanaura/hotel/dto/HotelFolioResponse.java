package com.scanaura.hotel.dto;
import java.math.BigDecimal; import java.util.List;
public record HotelFolioResponse(List<HotelFolioItemResponse> items,BigDecimal totalOpenAmount) {}
