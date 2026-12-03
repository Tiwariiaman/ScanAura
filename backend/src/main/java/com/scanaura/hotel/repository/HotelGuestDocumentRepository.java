package com.scanaura.hotel.repository;

import com.scanaura.hotel.entity.HotelGuestDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface HotelGuestDocumentRepository extends JpaRepository<HotelGuestDocument, UUID> {
    Optional<HotelGuestDocument> findByStorageKey(String storageKey);
    Optional<HotelGuestDocument> findByIdAndGuest_Reservation_Id(UUID id, UUID reservationId);
    Optional<HotelGuestDocument> findByIdAndGuest_Reservation_Business_Id(UUID id, UUID businessId);
    java.util.List<HotelGuestDocument> findByGuest_Reservation_IdOrderByCreatedAtAsc(UUID reservationId);
    boolean existsByGuest_Id(UUID guestId);
}
