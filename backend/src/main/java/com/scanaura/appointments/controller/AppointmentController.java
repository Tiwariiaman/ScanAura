package com.scanaura.appointments.controller;
import com.scanaura.appointments.dto.*; import com.scanaura.appointments.service.AppointmentService; import com.scanaura.common.response.ApiResponse;
import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.time.LocalDate; import java.util.*;
@RestController @RequiredArgsConstructor
public class AppointmentController {
 private final AppointmentService service;
 @GetMapping("/api/public/q/{qrCode}/appointments/slots") public ResponseEntity<ApiResponse<List<AvailableSlotResponse>>> slots(@PathVariable String qrCode,@RequestParam UUID serviceId,@RequestParam LocalDate date){return ResponseEntity.ok(new ApiResponse<>(true,"Available slots fetched.",service.available(qrCode,serviceId,date)));}
 @PostMapping("/api/public/q/{qrCode}/appointments") public ResponseEntity<ApiResponse<AppointmentResponse>> request(@PathVariable String qrCode,@Valid @RequestBody CreateAppointmentRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,"Appointment request submitted. Await owner approval.",service.request(qrCode,r)));}
 @GetMapping("/api/public/q/{qrCode}/appointments/track") public ResponseEntity<ApiResponse<AppointmentResponse>> track(@PathVariable String qrCode,@RequestParam UUID appointmentId,@RequestParam String phone){return ResponseEntity.ok(new ApiResponse<>(true,"Appointment status fetched.",service.trackPublic(qrCode,appointmentId,phone)));}
 @GetMapping("/api/v1/appointments/settings") public ResponseEntity<ApiResponse<List<AppointmentSettingsResponse>>> settings(){return ResponseEntity.ok(new ApiResponse<>(true,"Appointment settings fetched.",service.getSettings()));}
 @PutMapping("/api/v1/appointments/settings") public ResponseEntity<ApiResponse<AppointmentSettingsResponse>> saveSettings(@Valid @RequestBody AppointmentSettingsRequest r){return ResponseEntity.ok(new ApiResponse<>(true,"Appointment settings saved.",service.saveSettings(r)));}
 @GetMapping("/api/v1/appointments") public ResponseEntity<ApiResponse<List<AppointmentResponse>>> appointments(@RequestParam(required=false) LocalDate date){return ResponseEntity.ok(new ApiResponse<>(true,"Appointments fetched.",service.ownerAppointments(date)));}
 @PatchMapping("/api/v1/appointments/{id}/status") public ResponseEntity<ApiResponse<AppointmentResponse>> status(@PathVariable UUID id,@Valid @RequestBody AppointmentStatusRequest r){return ResponseEntity.ok(new ApiResponse<>(true,"Appointment status updated.",service.updateStatus(id,r)));}
 @PatchMapping("/api/v1/appointments/{id}/reschedule") public ResponseEntity<ApiResponse<AppointmentResponse>> reschedule(@PathVariable UUID id,@Valid @RequestBody RescheduleAppointmentRequest r){return ResponseEntity.ok(new ApiResponse<>(true,"Appointment rescheduled.",service.reschedule(id,r)));}
}
