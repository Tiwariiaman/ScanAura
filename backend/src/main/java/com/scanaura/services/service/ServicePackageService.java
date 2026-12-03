package com.scanaura.services.service;
import com.scanaura.services.dto.*; import java.util.List; import java.util.UUID;
public interface ServicePackageService { ServicePackageResponse create(ServicePackageRequest request); ServicePackageResponse update(UUID id,ServicePackageRequest request); void deactivate(UUID id); List<ServicePackageResponse> listMine(); List<ServicePackageResponse> listPublic(String qrCode); }
