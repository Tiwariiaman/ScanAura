package com.scanaura.hotel.dto;
import com.scanaura.hotel.enums.HotelCheckoutRequestStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
public record HotelCheckoutRequestResponse(UUID id, UUID reservationId, UUID guestId, String guestName, String roomNumber, HotelCheckoutRequestStatus status, LocalDateTime requestedAt, String ownerNote, BigDecimal roomCharges, BigDecimal additionalCharges, BigDecimal paymentsReceived, BigDecimal balanceDue) {}
