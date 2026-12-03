package com.scanaura.hotel.dto;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
public record HotelReservationTrackingResponse(UUID reservationId, String referenceCode, String status, String roomCategory, String roomNumber, String guestName, LocalDate checkInDate, LocalDate checkOutDate, BigDecimal quotedTotal, LocalDateTime checkedInAt, LocalDateTime checkedOutAt, String paymentMethod, String paymentStatus, List<HotelReservationGuestResponse> guests) {}
