package com.scanaura.services.service;
import com.scanaura.services.dto.*; import java.util.List; import java.util.UUID;
public interface ServiceOfferingService {
    ServiceOfferingResponse create(ServiceOfferingRequest request);
    ServiceOfferingResponse update(UUID id, ServiceOfferingRequest request);
    void delete(UUID id);
    List<ServiceOfferingResponse> listMine();
    List<ServiceOfferingResponse> listPublic(String qrCode);
}
