package com.scanaura.analytics.dto;
import java.time.LocalDate; import java.util.Map;
public record AnalyticsSummaryResponse(LocalDate from,LocalDate to,Map<String,Long> events,long totalEvents) {}
