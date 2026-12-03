package com.scanaura.hotel;

import com.scanaura.hotel.service.HotelDateRules;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class HotelDateRulesTest {
    @Test
    void acceptsFutureStay() {
        LocalDate today = LocalDate.of(2026, 11, 21);
        assertTrue(HotelDateRules.isValidStay(today.plusDays(1), today.plusDays(2), today));
    }

    @Test
    void rejectsPastCheckIn() {
        LocalDate today = LocalDate.of(2026, 11, 21);
        assertFalse(HotelDateRules.isValidStay(today.minusDays(1), today.plusDays(1), today));
    }

    @Test
    void rejectsSameDayCheckout() {
        LocalDate today = LocalDate.of(2026, 11, 21);
        assertFalse(HotelDateRules.isValidStay(today, today, today));
    }
}
