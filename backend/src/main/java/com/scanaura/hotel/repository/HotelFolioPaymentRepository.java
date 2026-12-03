package com.scanaura.hotel.repository;
import com.scanaura.hotel.entity.HotelFolioPayment; import org.springframework.data.jpa.repository.JpaRepository; import java.util.UUID;
public interface HotelFolioPaymentRepository extends JpaRepository<HotelFolioPayment,UUID> { java.util.List<HotelFolioPayment> findByGuest_IdOrderByReceivedAtAsc(UUID guestId); }
