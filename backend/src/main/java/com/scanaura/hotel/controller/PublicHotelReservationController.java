package com.scanaura.hotel.controller;

import com.scanaura.common.response.ApiResponse;
import com.scanaura.hotel.dto.*;
import com.scanaura.hotel.service.HotelOperationsService;
import com.scanaura.hotel.service.HotelReservationWorkflowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.UUID;

@RestController @RequiredArgsConstructor @RequestMapping("/api/public/hotels")
public class PublicHotelReservationController {
    private final HotelOperationsService legacyService;
    private final HotelReservationWorkflowService workflow;

    @PostMapping("/{slug}/reservations")
    public ResponseEntity<ApiResponse<HotelReservationResponse>> requestLegacy(@PathVariable String slug, @Valid @RequestBody CreateHotelReservationRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,"Legacy reservation request submitted.",legacyService.requestReservation(slug,req)));
    }
    @GetMapping("/{slug}/room-types") public ResponseEntity<ApiResponse<List<HotelRoomTypeResponse>>> roomTypes(@PathVariable String slug,
            @RequestParam(required=false) java.time.LocalDate checkIn, @RequestParam(required=false) java.time.LocalDate checkOut) {
        return ResponseEntity.ok(new ApiResponse<>(true,"Room categories fetched.",workflow.roomTypes(slug,checkIn,checkOut)));
    }
    @GetMapping("/{slug}/settings") public ResponseEntity<ApiResponse<HotelSettingsResponse>> settings(@PathVariable String slug) {
        return ResponseEntity.ok(new ApiResponse<>(true,"Hotel settings fetched.",workflow.getSettings(slug)));
    }
    @PostMapping("/{slug}/reservations-v2") public ResponseEntity<ApiResponse<HotelReservationResponse>> request(@PathVariable String slug,@Valid @RequestBody CreateHotelReservationV2Request req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,"Reservation request submitted. The hotel will review and assign a room.",workflow.requestReservation(slug,req)));
    }
    @PostMapping(value="/{slug}/reservations/{reservationId}/guests/{guestId}/documents", consumes="multipart/form-data")
    public ResponseEntity<ApiResponse<String>> uploadDocument(@PathVariable String slug,@PathVariable UUID reservationId,@PathVariable UUID guestId,@RequestParam String phone,@RequestPart("file") MultipartFile file) {
        var doc=workflow.uploadGuestDocument(slug,reservationId,phone,guestId,file);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,"Guest document uploaded securely.",doc.getId().toString()));
    }
    @PostMapping("/{slug}/reservations/{reservationId}/payment-method")
    public ResponseEntity<ApiResponse<HotelReservationResponse>> selectPaymentMethod(@PathVariable String slug,@PathVariable String reservationId,@RequestParam String phone,@Valid @RequestBody SelectHotelPaymentRequest req) {
        return ResponseEntity.ok(new ApiResponse<>(true,"Payment method saved.",workflow.selectPaymentMethod(slug,reservationId,phone,req.paymentMethod())));
    }
    @GetMapping("/{slug}/reservations/track") public ResponseEntity<ApiResponse<HotelReservationTrackingResponse>> track(@PathVariable String slug,@RequestParam String reservationId,@RequestParam String phone) {
        return ResponseEntity.ok(new ApiResponse<>(true,"Reservation status fetched.",workflow.track(slug,reservationId,phone)));
    }
    @PostMapping("/{slug}/reservations/{reservationId}/checkout-request") public ResponseEntity<ApiResponse<String>> checkout(@PathVariable String slug,@PathVariable String reservationId,@RequestParam String phone) {
        workflow.requestCheckout(slug,reservationId,phone); return ResponseEntity.ok(new ApiResponse<>(true,"Checkout request sent to the hotel.","PENDING"));
    }
}
