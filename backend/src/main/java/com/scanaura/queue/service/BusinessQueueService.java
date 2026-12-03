package com.scanaura.queue.service;

import com.scanaura.business.entity.Business;
import com.scanaura.business.repository.BusinessRepository;
import com.scanaura.common.exception.BusinessException;
import com.scanaura.publicapi.service.PublicQrBusinessResolver;
import com.scanaura.common.util.SecurityUtil;
import com.scanaura.queue.dto.*;
import com.scanaura.queue.entity.BusinessQueueToken;
import com.scanaura.queue.enums.QueueTokenStatus;
import com.scanaura.queue.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*; import java.util.*;

@Service @RequiredArgsConstructor
public class BusinessQueueService {
 private static final ZoneId DEFAULT_ZONE = ZoneId.of("Asia/Kolkata");
 private static final List<QueueTokenStatus> ACTIVE = List.of(QueueTokenStatus.WAITING, QueueTokenStatus.CALLED, QueueTokenStatus.SERVING);
 private final BusinessRepository businesses; private final PublicQrBusinessResolver publicQrBusinessResolver; private final BusinessQueueTokenRepository tokens; private final QueueCounterRepository counters; private final com.scanaura.subscription.service.PlanFeatureAccessService featureAccess;
 @Transactional
 public QueueTokenResponse createPublic(String qr, CreateQueueTokenRequest request) {
  Business b=publicQrBusinessResolver.resolveActiveBusiness(qr);
  featureAccess.requireBusinessType(b, com.scanaura.common.enums.BusinessType.SERVICES); featureAccess.requireBusinessFeature(b,"QUEUE_MANAGEMENT"); return create(b,request);
 }
 @Transactional
 public QueueTokenResponse createForOwner(CreateQueueTokenRequest request) { Business b=myBusiness(); featureAccess.requireBusinessType(b, com.scanaura.common.enums.BusinessType.SERVICES); featureAccess.requireBusinessFeature(b,"QUEUE_MANAGEMENT"); return create(b,request); }
 private QueueTokenResponse create(Business b,CreateQueueTokenRequest r) {
  LocalDate day=LocalDate.now(DEFAULT_ZONE); int number=counters.nextToken(b.getId(),day);
  BusinessQueueToken t=new BusinessQueueToken(); t.setBusiness(b); t.setOperatingDate(day); t.setTokenNumber(number); t.setTrackingCode(com.scanaura.common.util.ReferenceCodeGenerator.generate("Q"));
  t.setCustomerName(r.getCustomerName().trim()); t.setCustomerPhone(r.getCustomerPhone().trim()); t.setServiceLabel(clean(r.getServiceLabel())); t.setCustomerNote(clean(r.getCustomerNote()));
  return map(tokens.save(t));
 }
 @Transactional(readOnly=true)
 public List<QueueTokenResponse> dashboard() { Business b=myBusiness(); featureAccess.requireBusinessType(b, com.scanaura.common.enums.BusinessType.SERVICES); featureAccess.requireBusinessFeature(b,"QUEUE_MANAGEMENT"); LocalDate day=LocalDate.now(DEFAULT_ZONE); return tokens.findByBusinessAndOperatingDateOrderByTokenNumberAsc(b,day).stream().map(this::map).toList(); }
 @Transactional
 public QueueTokenResponse callNext() { Business b=myBusiness(); featureAccess.requireBusinessType(b, com.scanaura.common.enums.BusinessType.SERVICES); featureAccess.requireBusinessFeature(b,"QUEUE_MANAGEMENT"); LocalDate day=LocalDate.now(DEFAULT_ZONE); BusinessQueueToken t=tokens.findFirstByBusinessAndOperatingDateAndStatusOrderByTokenNumberAsc(b,day,QueueTokenStatus.WAITING).orElseThrow(()->new BusinessException("No waiting customers in the queue.")); t.setStatus(QueueTokenStatus.CALLED); t.setCalledAt(LocalDateTime.now(DEFAULT_ZONE)); return map(tokens.save(t)); }
 @Transactional
 public QueueTokenResponse update(UUID id,QueueStatusRequest r) {
  Business b=myBusiness(); featureAccess.requireBusinessType(b, com.scanaura.common.enums.BusinessType.SERVICES); featureAccess.requireBusinessFeature(b,"QUEUE_MANAGEMENT"); BusinessQueueToken t=tokens.findByIdAndBusiness(id,b).orElseThrow(()->new BusinessException("Queue token not found."));
  QueueTokenStatus from=t.getStatus(), to=r.getStatus();
  boolean ok=switch(from){case WAITING -> to==QueueTokenStatus.CALLED||to==QueueTokenStatus.SKIPPED||to==QueueTokenStatus.CANCELLED; case CALLED -> to==QueueTokenStatus.SERVING||to==QueueTokenStatus.SKIPPED||to==QueueTokenStatus.CANCELLED; case SERVING -> to==QueueTokenStatus.COMPLETED||to==QueueTokenStatus.SKIPPED; default -> false;};
  if(!ok) throw new BusinessException("Invalid queue status transition.");
  if(to==QueueTokenStatus.SERVING) { for(BusinessQueueToken other:tokens.findByBusinessAndOperatingDateOrderByTokenNumberAsc(b,t.getOperatingDate())) if(other.getStatus()==QueueTokenStatus.SERVING && !other.getId().equals(t.getId())) throw new BusinessException("Complete the currently serving token before starting another."); t.setServingAt(LocalDateTime.now(DEFAULT_ZONE)); }
  if(to==QueueTokenStatus.CALLED) t.setCalledAt(LocalDateTime.now(DEFAULT_ZONE));
  if(to==QueueTokenStatus.COMPLETED) t.setCompletedAt(LocalDateTime.now(DEFAULT_ZONE));
  t.setStatus(to); return map(tokens.save(t));
 }
 @Transactional(readOnly=true)
 public QueueTrackingResponse track(String qrCode,String trackingCode,String phone) { Business b=publicQrBusinessResolver.resolveActiveBusiness(qrCode); featureAccess.requireBusinessType(b, com.scanaura.common.enums.BusinessType.SERVICES); featureAccess.requireBusinessFeature(b,"QUEUE_MANAGEMENT"); BusinessQueueToken t=tokens.findByTrackingCodeAndBusinessAndCustomerPhone(trackingCode,b,phone.trim()).orElseThrow(()->new BusinessException("Queue token not found. Check tracking number and phone.")); QueueTokenResponse r=map(t); return new QueueTrackingResponse(r.getTrackingCode(),r.getBusinessName(),r.getOperatingDate(),r.getTokenNumber(),r.getServiceLabel(),r.getStatus(),r.getCustomersAhead(),r.getCurrentlyServingToken(),r.getCreatedAt(),r.getCalledAt(),r.getServingAt(),r.getCompletedAt()); }
 private Business myBusiness(){return businesses.findByOwner(SecurityUtil.getCurrentUser()).orElseThrow(()->new BusinessException("Business not found."));}
 private QueueTokenResponse map(BusinessQueueToken t){ long ahead=tokens.countByBusinessAndOperatingDateAndStatusIn(t.getBusiness(),t.getOperatingDate(),List.of(QueueTokenStatus.WAITING)); if(t.getStatus()!=QueueTokenStatus.WAITING) ahead=0; Integer serving=tokens.findFirstByBusinessAndOperatingDateAndStatusOrderByTokenNumberAsc(t.getBusiness(),t.getOperatingDate(),QueueTokenStatus.SERVING).map(BusinessQueueToken::getTokenNumber).orElse(null); if(t.getStatus()==QueueTokenStatus.WAITING) ahead=tokens.findByBusinessAndOperatingDateOrderByTokenNumberAsc(t.getBusiness(),t.getOperatingDate()).stream().filter(x->x.getTokenNumber()<t.getTokenNumber()&&ACTIVE.contains(x.getStatus())).count(); return QueueTokenResponse.builder().id(t.getId()).trackingCode(t.getTrackingCode()).businessName(t.getBusiness().getBusinessName()).operatingDate(t.getOperatingDate()).tokenNumber(t.getTokenNumber()).customerName(t.getCustomerName()).customerPhone(t.getCustomerPhone()).serviceLabel(t.getServiceLabel()).customerNote(t.getCustomerNote()).status(t.getStatus()).customersAhead(ahead).currentlyServingToken(serving).createdAt(t.getCreatedAt()).calledAt(t.getCalledAt()).servingAt(t.getServingAt()).completedAt(t.getCompletedAt()).build(); }
 private String clean(String s){return s==null||s.isBlank()?null:s.trim();}
}
