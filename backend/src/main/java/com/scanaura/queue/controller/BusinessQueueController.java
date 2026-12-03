package com.scanaura.queue.controller;
import com.scanaura.common.response.ApiResponse; import com.scanaura.queue.dto.*; import com.scanaura.queue.service.BusinessQueueService;
import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequiredArgsConstructor
public class BusinessQueueController {
 private final BusinessQueueService service;
 @PostMapping("/api/public/q/{qrCode}/queue") public ResponseEntity<ApiResponse<QueueTokenResponse>> publicCreate(@PathVariable String qrCode,@Valid @RequestBody CreateQueueTokenRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,"Queue token created.",service.createPublic(qrCode,r)));}
 @GetMapping("/api/public/q/{qrCode}/queue/track") public ResponseEntity<ApiResponse<QueueTrackingResponse>> track(@PathVariable String qrCode,@RequestParam String trackingCode,@RequestParam String phone){return ResponseEntity.ok(new ApiResponse<>(true,"Queue token fetched.",service.track(qrCode,trackingCode,phone)));}
 @PostMapping("/api/v1/queue") public ResponseEntity<ApiResponse<QueueTokenResponse>> ownerCreate(@Valid @RequestBody CreateQueueTokenRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,"Queue token created.",service.createForOwner(r)));}
 @PostMapping("/api/v1/queue/next") public ResponseEntity<ApiResponse<QueueTokenResponse>> callNext(){return ResponseEntity.ok(new ApiResponse<>(true,"Next customer called.",service.callNext()));}
 @GetMapping("/api/v1/queue") public ResponseEntity<ApiResponse<List<QueueTokenResponse>>> dashboard(){return ResponseEntity.ok(new ApiResponse<>(true,"Queue fetched.",service.dashboard()));}
 @PatchMapping("/api/v1/queue/{id}/status") public ResponseEntity<ApiResponse<QueueTokenResponse>> update(@PathVariable UUID id,@Valid @RequestBody QueueStatusRequest r){return ResponseEntity.ok(new ApiResponse<>(true,"Queue status updated.",service.update(id,r)));}
}
