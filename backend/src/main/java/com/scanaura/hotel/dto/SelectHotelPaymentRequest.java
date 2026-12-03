package com.scanaura.hotel.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
public record SelectHotelPaymentRequest(@NotBlank @Pattern(regexp="PAY_AT_RECEPTION|ONLINE") String paymentMethod) {}
