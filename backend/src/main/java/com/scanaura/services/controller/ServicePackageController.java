package com.scanaura.services.controller;
import com.scanaura.common.response.ApiResponse; import com.scanaura.services.dto.*; import com.scanaura.services.service.ServicePackageService; import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.List; import java.util.UUID;
@RestController @RequiredArgsConstructor public class ServicePackageController {private final ServicePackageService service;
 @PostMapping("/api/v1/service-packages") public ResponseEntity<ApiResponse<ServicePackageResponse>> create(@Valid @RequestBody ServicePackageRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,"Package created.",service.create(r)));}
 @GetMapping("/api/v1/service-packages") public ResponseEntity<ApiResponse<List<ServicePackageResponse>>> list(){return ResponseEntity.ok(new ApiResponse<>(true,"Packages fetched.",service.listMine()));}
 @PutMapping("/api/v1/service-packages/{id}") public ResponseEntity<ApiResponse<ServicePackageResponse>> update(@PathVariable UUID id,@Valid @RequestBody ServicePackageRequest r){return ResponseEntity.ok(new ApiResponse<>(true,"Package updated.",service.update(id,r)));}
 @DeleteMapping("/api/v1/service-packages/{id}") public ResponseEntity<ApiResponse<String>> delete(@PathVariable UUID id){service.deactivate(id);return ResponseEntity.ok(new ApiResponse<>(true,"Package deactivated.","OK"));}
 @GetMapping("/api/public/q/{qrCode}/service-packages") public ResponseEntity<ApiResponse<List<ServicePackageResponse>>> publicList(@PathVariable String qrCode){return ResponseEntity.ok(new ApiResponse<>(true,"Packages fetched.",service.listPublic(qrCode)));}
}
