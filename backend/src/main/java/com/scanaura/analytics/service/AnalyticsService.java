
package com.scanaura.analytics.service;

import com.scanaura.analytics.dto.*;
import com.scanaura.analytics.entity.BusinessAnalyticsEvent;
import com.scanaura.analytics.repository.BusinessAnalyticsEventRepository;
import com.scanaura.business.entity.Business;
import com.scanaura.business.repository.BusinessRepository;
import com.scanaura.common.exception.BusinessException;
import com.scanaura.common.util.SecurityUtil;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

 private final BusinessAnalyticsEventRepository repository;
 private final BusinessRepository businessRepository;

 @Transactional
 public void record(String slug, RecordAnalyticsEventRequest req) {

  if (req.eventType() ==
          com.scanaura.analytics.enums.AnalyticsEventType.ORDER_CREATED ||
          req.eventType() ==
                  com.scanaura.analytics.enums.AnalyticsEventType.ORDER_COMPLETED) {

   throw new BusinessException(
           "Order analytics events can only be written by trusted backend workflows."
   );
  }

  Business business = businessRepository
          .findByPublicSlugIgnoreCase(slug)
          .filter(Business::getActive)
          .orElseThrow(() -> new BusinessException("Business not found."));

  BusinessAnalyticsEvent event = new BusinessAnalyticsEvent();

  event.setBusiness(business);
  event.setEventType(req.eventType());
  event.setSubjectId(req.subjectId());
  event.setSource(req.source());

  repository.save(event);
 }

 @Transactional(readOnly = true)
 public AnalyticsSummaryResponse summary(LocalDate from, LocalDate to) {

  if (from == null ||
          to == null ||
          to.isBefore(from) ||
          ChronoUnit.DAYS.between(from, to) > 366) {

   throw new BusinessException(
           "Select a valid date range of up to 366 days."
   );
  }

  Business business = businessRepository
          .findByOwner(SecurityUtil.getCurrentUser())
          .orElseThrow(() -> new BusinessException("Business not found."));

  LocalDateTime start = from.atStartOfDay();
  LocalDateTime end = to.plusDays(1).atStartOfDay();

  Map<String, Long> values = new LinkedHashMap<>();

  for (Object[] row : repository.summarize(
          business.getId(),
          start,
          end
  )) {
   values.put(
           row[0].toString(),
           ((Number) row[1]).longValue()
   );
  }

  long total = values.values()
          .stream()
          .mapToLong(Long::longValue)
          .sum();

  return new AnalyticsSummaryResponse(
          from,
          to,
          values,
          total
  );
 }
}
