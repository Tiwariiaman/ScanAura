
package com.scanaura.hotel.controller;

import com.scanaura.common.response.ApiResponse;
import com.scanaura.hotel.dto.*;
import com.scanaura.hotel.enums.HotelRoomStatus;
import com.scanaura.hotel.service.HotelOperationsService;
import com.scanaura.hotel.service.HotelReservationWorkflowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/hotel")
public class HotelOperationsController {

 private final HotelOperationsService service;
 private final HotelReservationWorkflowService workflow;

 // ---------------- ROOM TYPES ----------------

 @PostMapping("/room-types")
 public ResponseEntity<ApiResponse<HotelRoomTypeResponse>> createRoomType(
         @Valid @RequestBody CreateHotelRoomTypeRequest req) {

  return ResponseEntity.status(HttpStatus.CREATED)
          .body(new ApiResponse<>(
                  true,
                  "Room category created.",
                  workflow.createRoomType(req)
          ));
 }

 @GetMapping("/room-types")
 public ResponseEntity<ApiResponse<List<HotelRoomTypeResponse>>> roomTypes() {

  return ResponseEntity.ok(
          new ApiResponse<>(
                  true,
                  "Room categories fetched.",
                  workflow.ownerRoomTypes()
          )
  );
 }

 // ---------------- PHYSICAL ROOMS ----------------

 @PostMapping("/physical-rooms")
 public ResponseEntity<ApiResponse<HotelRoomResponse>> createPhysicalRoom(
         @Valid @RequestBody CreateHotelPhysicalRoomRequest req) {

  return ResponseEntity.status(HttpStatus.CREATED)
          .body(new ApiResponse<>(
                  true,
                  "Physical room created.",
                  workflow.createPhysicalRoom(req)
          ));
 }

 @PostMapping("/physical-rooms/bulk")
 public ResponseEntity<ApiResponse<List<HotelRoomResponse>>> createPhysicalRooms(
         @Valid @RequestBody CreateHotelPhysicalRoomsRequest req) {

  return ResponseEntity.status(HttpStatus.CREATED)
          .body(new ApiResponse<>(
                  true,
                  "Physical rooms created.",
                  workflow.createPhysicalRooms(req)
          ));
 }

 // ---------------- HOTEL SETTINGS ----------------

 @GetMapping("/settings")
 public ResponseEntity<ApiResponse<HotelSettingsResponse>> settings() {

  return ResponseEntity.ok(
          new ApiResponse<>(
                  true,
                  "Hotel settings fetched.",
                  workflow.ownerSettings()
          )
  );
 }

 @PutMapping("/settings")
 public ResponseEntity<ApiResponse<HotelSettingsResponse>> settings(
         @Valid @RequestBody HotelSettingsRequest req) {

  return ResponseEntity.ok(
          new ApiResponse<>(
                  true,
                  "Hotel settings saved.",
                  workflow.updateSettings(req)
          )
  );
 }

 // ---------------- RESERVATION APPROVAL ----------------

 @PostMapping("/reservations/{id}/assign-and-approve")
 public ResponseEntity<ApiResponse<HotelReservationResponse>> assignAndApprove(
         @PathVariable UUID id,
         @Valid @RequestBody AssignHotelRoomRequest req) {

  return ResponseEntity.ok(
          new ApiResponse<>(
                  true,
                  "Room assigned and reservation approved.",
                  workflow.assignAndApprove(id, req)
          )
  );
 }

 @GetMapping("/reservations")
 public ResponseEntity<ApiResponse<List<HotelReservationResponse>>> reservations() {

  return ResponseEntity.ok(
          new ApiResponse<>(
                  true,
                  "Reservations fetched.",
                  workflow.ownerReservations()
          )
  );
 }

 @PostMapping("/reservations/{id}/approve")
 public ResponseEntity<ApiResponse<HotelReservationResponse>> approve(
         @PathVariable UUID id,
         @RequestBody(required = false) HotelReservationDecisionRequest req) {

  return ResponseEntity.ok(
          new ApiResponse<>(
                  true,
                  "Reservation approved.",
                  service.decideReservation(
                          id,
                          true,
                          req == null ? null : req.note()
                  )
          )
  );
 }

 @PostMapping("/reservations/{id}/reject")
 public ResponseEntity<ApiResponse<HotelReservationResponse>> reject(
         @PathVariable UUID id,
         @RequestBody(required = false) HotelReservationDecisionRequest req) {

  return ResponseEntity.ok(
          new ApiResponse<>(
                  true,
                  "Reservation rejected.",
                  service.decideReservation(
                          id,
                          false,
                          req == null ? null : req.note()
                  )
          )
  );
 }

 // ---------------- CHECKOUT REQUESTS ----------------

 @GetMapping("/checkout-requests")
 public ResponseEntity<ApiResponse<List<HotelCheckoutRequestResponse>>> checkoutRequests() {

  return ResponseEntity.ok(
          new ApiResponse<>(
                  true,
                  "Checkout requests fetched.",
                  workflow.pendingCheckoutRequests()
          )
  );
 }

 @PostMapping("/checkout-requests/{id}/approve")
 public ResponseEntity<ApiResponse<HotelCheckoutRequestResponse>> approveCheckout(
         @PathVariable UUID id,
         @RequestBody(required = false) HotelReservationDecisionRequest req) {

  return ResponseEntity.ok(
          new ApiResponse<>(
                  true,
                  "Checkout approved.",
                  workflow.decideCheckout(
                          id,
                          true,
                          req == null ? null : req.note()
                  )
          )
  );
 }

 @PostMapping("/checkout-requests/{id}/reject")
 public ResponseEntity<ApiResponse<HotelCheckoutRequestResponse>> rejectCheckout(
         @PathVariable UUID id,
         @RequestBody(required = false) HotelReservationDecisionRequest req) {

  return ResponseEntity.ok(
          new ApiResponse<>(
                  true,
                  "Checkout request rejected.",
                  workflow.decideCheckout(
                          id,
                          false,
                          req == null ? null : req.note()
                  )
          )
  );
 }

 // ---------------- ROOM MANAGEMENT ----------------

 @PatchMapping("/rooms/{id}/cleaned")
 public ResponseEntity<ApiResponse<String>> roomCleaned(
         @PathVariable UUID id) {

  workflow.markRoomClean(id);

  return ResponseEntity.ok(
          new ApiResponse<>(
                  true,
                  "Room marked available.",
                  "AVAILABLE"
          )
  );
 }

 @PostMapping("/rooms")
 public ResponseEntity<ApiResponse<HotelRoomResponse>> createRoom(
         @Valid @RequestBody CreateHotelRoomRequest req) {

  return ResponseEntity.status(HttpStatus.CREATED)
          .body(new ApiResponse<>(
                  true,
                  "Room created.",
                  service.createRoom(req)
          ));
 }

 @GetMapping("/rooms")
 public ResponseEntity<ApiResponse<List<HotelRoomResponse>>> rooms() {

  return ResponseEntity.ok(
          new ApiResponse<>(
                  true,
                  "Rooms fetched.",
                  service.rooms()
          )
  );
 }

 @PatchMapping("/rooms/{id}/status")
 public ResponseEntity<ApiResponse<HotelRoomResponse>> roomStatus(
         @PathVariable UUID id,
         @RequestParam HotelRoomStatus status) {

  return ResponseEntity.ok(
          new ApiResponse<>(
                  true,
                  "Room status updated.",
                  service.setRoomStatus(id, status)
          )
  );
 }

 // ---------------- GUEST MANAGEMENT ----------------

// @PostMapping("/guests/walk-in-check-in")
// public ResponseEntity<ApiResponse<HotelGuestResponse>> walkInCheckIn(
//         @Valid @RequestBody HotelWalkInCheckInRequest req) {
//
//  return ResponseEntity.status(HttpStatus.CREATED)
//          .body(new ApiResponse<>(
//                  true,
//                  "Walk-in guest checked in.",
//                  service.checkInWalkIn(req)
//          ));
// }

 @GetMapping("/guests")
 public ResponseEntity<ApiResponse<List<HotelGuestResponse>>> guests() {

  return ResponseEntity.ok(
          new ApiResponse<>(
                  true,
                  "Guests fetched.",
                  service.guests()
          )
  );
 }

 @PostMapping("/reservations/{id}/check-in")
 public ResponseEntity<ApiResponse<HotelGuestResponse>> checkIn(
         @PathVariable UUID id) {

  return ResponseEntity.ok(
          new ApiResponse<>(
                  true,
                  "Guest checked in.",
                  service.checkIn(id)
          )
  );
 }

 @PostMapping("/guests/{id}/check-out")
 public ResponseEntity<ApiResponse<HotelGuestResponse>> checkOut(
         @PathVariable UUID id) {

  return ResponseEntity.ok(
          new ApiResponse<>(
                  true,
                  "Guest checked out.",
                  service.checkOut(id)
          )
  );
 }

 // ---------------- GUEST FOLIO ----------------

 @PostMapping("/guests/{id}/folio")
 public ResponseEntity<ApiResponse<HotelFolioItemResponse>> addCharge(
         @PathVariable UUID id,
         @Valid @RequestBody CreateFolioChargeRequest req) {

  return ResponseEntity.status(HttpStatus.CREATED)
          .body(new ApiResponse<>(
                  true,
                  "Charge added.",
                  service.addCharge(id, req)
          ));
 }

 @GetMapping("/guests/{id}/folio")
 public ResponseEntity<ApiResponse<HotelFolioResponse>> folio(
         @PathVariable UUID id) {

  return ResponseEntity.ok(
          new ApiResponse<>(
                  true,
                  "Folio fetched.",
                  service.folio(id)
          )
  );
 }

 @PostMapping("/guests/{id}/folio/payments")
 public ResponseEntity<ApiResponse<String>> recordPayment(
         @PathVariable UUID id,
         @Valid @RequestBody RecordFolioPaymentRequest req) {

  service.recordFolioPayment(id, req);

  return ResponseEntity.ok(
          new ApiResponse<>(
                  true,
                  "Folio payment recorded.",
                  "SETTLED"
          )
  );
 }

 // ---------------- GUEST DOCUMENTS ----------------

 @GetMapping("/reservations/{id}/documents")
 public ResponseEntity<ApiResponse<List<HotelGuestDocumentResponse>>> reservationDocuments(
         @PathVariable UUID id) {

  return ResponseEntity.ok(
          new ApiResponse<>(
                  true,
                  "Guest documents fetched.",
                  workflow.reservationDocuments(id)
          )
  );
 }

 @GetMapping("/guest-documents/{id}")
 public ResponseEntity<org.springframework.core.io.Resource> guestDocument(
         @PathVariable UUID id) {

  return ResponseEntity.ok()
          .header(
                  org.springframework.http.HttpHeaders.CACHE_CONTROL,
                  "no-store, no-cache, must-revalidate"
          )
          .header(
                  org.springframework.http.HttpHeaders.CONTENT_DISPOSITION,
                  "attachment"
          )
          .body(workflow.ownerDocument(id));
 }
}
