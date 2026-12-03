package com.scanaura.hotel.repository;

import com.scanaura.business.entity.Business;
import com.scanaura.hotel.entity.HotelSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface HotelSettingsRepository extends JpaRepository<HotelSettings, UUID> { Optional<HotelSettings> findByBusiness(Business business); }
