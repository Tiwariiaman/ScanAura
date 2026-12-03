package com.scanaura.analytics.dto;
import com.scanaura.analytics.enums.AnalyticsEventType; import jakarta.validation.constraints.*;
public record RecordAnalyticsEventRequest(@NotNull AnalyticsEventType eventType,@Size(max=80) String subjectId,@Size(max=80) String source) {}
