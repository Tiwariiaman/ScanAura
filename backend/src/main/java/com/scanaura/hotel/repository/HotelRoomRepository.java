package com.scanaura.hotel.repository;
import com.scanaura.business.entity.Business; import com.scanaura.hotel.entity.HotelRoom; import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.jpa.repository.Lock; import org.springframework.data.jpa.repository.Query; import org.springframework.data.repository.query.Param;
import java.util.List; import java.util.Optional; import java.util.UUID;
public interface HotelRoomRepository extends JpaRepository<HotelRoom,UUID> {
 List<HotelRoom> findByBusinessOrderByRoomNumberAsc(Business business);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select r from HotelRoom r where r.business=:business and lower(r.roomType)=lower(:roomType) and r.active=true and r.status=com.scanaura.hotel.enums.HotelRoomStatus.AVAILABLE order by r.roomNumber") List<HotelRoom> lockBookableRooms(@Param("business") Business business,@Param("roomType") String roomType);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select r from HotelRoom r where r.business=:business and r.category=:category and r.active=true and r.status not in (com.scanaura.hotel.enums.HotelRoomStatus.BLOCKED, com.scanaura.hotel.enums.HotelRoomStatus.MAINTENANCE) order by r.roomNumber") List<HotelRoom> lockBookableRoomsByCategory(@Param("business") Business business,@Param("category") com.scanaura.hotel.entity.HotelRoomType category);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select r from HotelRoom r where r.id=:id and r.business=:business") Optional<HotelRoom> lockByIdAndBusiness(@Param("id") UUID id,@Param("business") Business business);
 Optional<HotelRoom> findByIdAndBusiness(UUID id,Business business);
 boolean existsByBusinessAndRoomNumber(Business business, String roomNumber);
}
