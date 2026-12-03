package com.scanaura.hotel.repository;

import com.scanaura.hotel.entity.HotelReservationGuest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface HotelReservationGuestRepository extends JpaRepository<HotelReservationGuest, UUID> {
    List<HotelReservationGuest> findByReservation_IdOrderByGuestOrderAsc(UUID reservationId);
}
