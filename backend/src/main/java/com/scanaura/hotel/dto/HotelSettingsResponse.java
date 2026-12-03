package com.scanaura.hotel.dto;

import com.scanaura.payment.dto.PaymentOptionResponse;
import java.time.LocalTime;
import java.util.List;

public record HotelSettingsResponse(
        LocalTime checkInTime,
        LocalTime checkOutTime,
        Boolean requireGuestDocuments,
        Integer earlyCheckInGraceMinutes,
        Integer lateCheckOutGraceMinutes,
        List<PaymentOptionResponse> paymentOptions) {

    public HotelSettingsResponse(LocalTime checkInTime, LocalTime checkOutTime,
                                 Boolean requireGuestDocuments, Integer earlyCheckInGraceMinutes,
                                 Integer lateCheckOutGraceMinutes) {
        this(checkInTime, checkOutTime, requireGuestDocuments,
                earlyCheckInGraceMinutes, lateCheckOutGraceMinutes, List.of());
    }
}
