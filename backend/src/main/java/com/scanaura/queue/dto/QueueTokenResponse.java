package com.scanaura.queue.dto;
import com.scanaura.queue.enums.QueueTokenStatus;
import lombok.Builder; import lombok.Getter;
import java.time.LocalDate; import java.time.LocalDateTime; import java.util.UUID;
@Getter @Builder
public class QueueTokenResponse {
 private UUID id; private String trackingCode; private String businessName; private LocalDate operatingDate; private Integer tokenNumber;
 private String customerName; private String customerPhone; private String serviceLabel; private String customerNote;
 private QueueTokenStatus status; private long customersAhead; private Integer currentlyServingToken;
 private LocalDateTime createdAt; private LocalDateTime calledAt; private LocalDateTime servingAt; private LocalDateTime completedAt;
}
