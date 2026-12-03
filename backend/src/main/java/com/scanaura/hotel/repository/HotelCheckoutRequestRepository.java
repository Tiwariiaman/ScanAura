package com.scanaura.hotel.repository;

import com.scanaura.hotel.entity.HotelCheckoutRequest;
import com.scanaura.hotel.enums.HotelCheckoutRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HotelCheckoutRequestRepository extends JpaRepository<HotelCheckoutRequest, UUID> {
    List<HotelCheckoutRequest> findByReservation_Business_IdAndStatusOrderByCreatedAtDesc(UUID businessId, HotelCheckoutRequestStatus status);
    Optional<HotelCheckoutRequest> findByIdAndReservation_Business_Id(UUID id, UUID businessId);
    boolean existsByReservation_IdAndStatus(UUID reservationId, HotelCheckoutRequestStatus status);
}
