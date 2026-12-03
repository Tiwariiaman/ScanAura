package com.scanaura.hotel.repository;

import com.scanaura.business.entity.Business;
import com.scanaura.hotel.entity.HotelRoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HotelRoomTypeRepository extends JpaRepository<HotelRoomType, UUID> {
    List<HotelRoomType> findByBusinessAndActiveTrueOrderByNameAsc(Business business);
    Optional<HotelRoomType> findByIdAndBusiness(UUID id, Business business);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select t from HotelRoomType t where t.id=:id and t.business=:business") Optional<HotelRoomType> lockByIdAndBusiness(@Param("id") UUID id, @Param("business") Business business);
}
