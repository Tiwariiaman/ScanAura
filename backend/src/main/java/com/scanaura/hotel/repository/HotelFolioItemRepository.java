package com.scanaura.hotel.repository;
import com.scanaura.hotel.entity.HotelFolioItem; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List; import java.util.UUID;
public interface HotelFolioItemRepository extends JpaRepository<HotelFolioItem,UUID> { List<HotelFolioItem> findByGuest_IdOrderByCreatedAtAsc(UUID guestId); }
