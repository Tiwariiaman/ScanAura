package com.scanaura.analytics.controller;
import com.scanaura.analytics.dto.*; import com.scanaura.analytics.service.AnalyticsService; import com.scanaura.common.response.ApiResponse; import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.http.ResponseEntity; import org.springframework.web.bind.annotation.*; import java.time.LocalDate;
@RestController @RequiredArgsConstructor public class AnalyticsController {
 private final AnalyticsService service;
 @PostMapping("/api/public/business/{slug}/analytics/events") public ResponseEntity<ApiResponse<String>> record(@PathVariable String slug,@Valid @RequestBody RecordAnalyticsEventRequest req){service.record(slug,req);return ResponseEntity.ok(new ApiResponse<>(true,"Event recorded.","OK"));}
 @GetMapping("/api/v1/business/analytics/summary") public ResponseEntity<ApiResponse<AnalyticsSummaryResponse>> summary(@RequestParam LocalDate from,@RequestParam LocalDate to){return ResponseEntity.ok(new ApiResponse<>(true,"Analytics fetched.",service.summary(from,to)));}
}
