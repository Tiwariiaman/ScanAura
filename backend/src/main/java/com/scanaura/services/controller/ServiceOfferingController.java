package com.scanaura.services.controller;
import com.scanaura.common.response.ApiResponse; import com.scanaura.services.dto.*; import com.scanaura.services.service.ServiceOfferingService;
import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.http.HttpStatus; import org.springframework.http.ResponseEntity; import org.springframework.web.bind.annotation.*; import java.util.List; import java.util.UUID;
@RestController @RequiredArgsConstructor
public class ServiceOfferingController {
 private final ServiceOfferingService service;
 @PostMapping("/api/v1/services") public ResponseEntity<ApiResponse<ServiceOfferingResponse>> create(@Valid @RequestBody ServiceOfferingRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,"Service created.",service.create(r)));}
 @GetMapping("/api/v1/services") public ResponseEntity<ApiResponse<List<ServiceOfferingResponse>>> mine(){return ResponseEntity.ok(new ApiResponse<>(true,"Services fetched.",service.listMine()));}
 @PutMapping("/api/v1/services/{id}") public ResponseEntity<ApiResponse<ServiceOfferingResponse>> update(@PathVariable UUID id,@Valid @RequestBody ServiceOfferingRequest r){return ResponseEntity.ok(new ApiResponse<>(true,"Service updated.",service.update(id,r)));}
 @DeleteMapping("/api/v1/services/{id}") public ResponseEntity<ApiResponse<String>> delete(@PathVariable UUID id){service.delete(id);return ResponseEntity.ok(new ApiResponse<>(true,"Service deactivated.","OK"));}
 @GetMapping("/api/public/q/{qrCode}/services") public ResponseEntity<ApiResponse<List<ServiceOfferingResponse>>> publicList(@PathVariable String qrCode){return ResponseEntity.ok(new ApiResponse<>(true,"Services fetched.",service.listPublic(qrCode)));}
}
