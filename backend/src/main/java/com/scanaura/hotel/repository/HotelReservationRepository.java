package com.scanaura.hotel.repository;
import com.scanaura.business.entity.Business; import com.scanaura.hotel.entity.HotelReservation; import com.scanaura.hotel.entity.HotelRoom; import com.scanaura.hotel.enums.HotelReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.jpa.repository.Query; import org.springframework.data.repository.query.Param;
import java.time.LocalDate; import java.util.List; import java.util.UUID;
public interface HotelReservationRepository extends JpaRepository<HotelReservation,UUID> {
 @Query("select case when count(r)>0 then true else false end from HotelReservation r where r.room=:room and r.status not in :excluded and r.checkInDate<:checkOut and r.checkOutDate>:checkIn") boolean hasOverlap(@Param("room") HotelRoom room,@Param("checkIn") LocalDate checkIn,@Param("checkOut") LocalDate checkOut,@Param("excluded") List<HotelReservationStatus> excluded);
 List<HotelReservation> findByBusinessOrderByCreatedAtDesc(Business business);
 java.util.Optional<HotelReservation> findByIdAndBusiness(UUID id,Business business);
 @Query("select count(r) from HotelReservation r where r.roomType=:roomType and r.status not in :excluded and r.checkInDate<:checkOut and r.checkOutDate>:checkIn") long countOverlappingByRoomType(@Param("roomType") com.scanaura.hotel.entity.HotelRoomType roomType,@Param("checkIn") LocalDate checkIn,@Param("checkOut") LocalDate checkOut,@Param("excluded") List<HotelReservationStatus> excluded);
 java.util.Optional<HotelReservation> findByIdAndGuestPhone(UUID id, String guestPhone);
 java.util.Optional<HotelReservation> findByReferenceCodeAndBusiness(String referenceCode, Business business);
 List<HotelReservation> findTop100ByBusinessAndGuestPhoneOrderByCreatedAtDesc(Business business, String guestPhone);
}
