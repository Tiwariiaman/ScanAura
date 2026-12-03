package com.scanaura.hotel.dto;
import java.util.UUID;
public record HotelReservationGuestResponse(UUID id, String name, String phone, String documentType, Boolean primaryGuest, Boolean documentUploaded) {}
