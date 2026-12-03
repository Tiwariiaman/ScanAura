package com.scanaura.queue.dto;

import com.scanaura.queue.enums.QueueTokenStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record QueueTrackingResponse(
        String trackingCode,
        String businessName,
        LocalDate operatingDate,
        Integer tokenNumber,
        String serviceLabel,
        QueueTokenStatus status,
        long customersAhead,
        Integer currentlyServingToken,
        LocalDateTime createdAt,
        LocalDateTime calledAt,
        LocalDateTime servingAt,
        LocalDateTime completedAt
) {}
