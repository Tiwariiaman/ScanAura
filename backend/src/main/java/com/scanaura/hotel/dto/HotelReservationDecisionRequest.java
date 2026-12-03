package com.scanaura.hotel.dto;
import jakarta.validation.constraints.Size;
public record HotelReservationDecisionRequest(@Size(max=1000) String note) {}
