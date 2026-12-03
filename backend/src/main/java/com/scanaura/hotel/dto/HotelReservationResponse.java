package com.scanaura.hotel.dto;

import com.scanaura.hotel.enums.HotelReservationStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record HotelReservationResponse(
        UUID id, String referenceCode, String roomNumber, String roomType, String guestName, String guestPhone, String guestEmail,
        LocalDate checkInDate, LocalDate checkOutDate, Integer guestCount, BigDecimal quotedTotal,
        HotelReservationStatus status, String customerNotes, String decisionNote,
        String paymentMethod, String paymentStatus, List<HotelReservationGuestResponse> guests) {

    /** Backward-compatible constructor for legacy reservation paths. */
    public HotelReservationResponse(UUID id, String roomNumber, String roomType, String guestName,
                                    String guestPhone, String guestEmail, LocalDate checkInDate,
                                    LocalDate checkOutDate, Integer guestCount, BigDecimal quotedTotal,
                                    HotelReservationStatus status, String customerNotes, String decisionNote) {
        this(id, null, roomNumber, roomType, guestName, guestPhone, guestEmail, checkInDate, checkOutDate,
                guestCount, quotedTotal, status, customerNotes, decisionNote, null, "PENDING", List.of());
    }

    public HotelReservationResponse(UUID id, String roomNumber, String roomType, String guestName,
                                    String guestPhone, String guestEmail, LocalDate checkInDate,
                                    LocalDate checkOutDate, Integer guestCount, BigDecimal quotedTotal,
                                    HotelReservationStatus status, String customerNotes, String decisionNote,
                                    List<HotelReservationGuestResponse> guests) {
        this(id, null, roomNumber, roomType, guestName, guestPhone, guestEmail, checkInDate, checkOutDate,
                guestCount, quotedTotal, status, customerNotes, decisionNote, null, "PENDING", guests);
    }
}
