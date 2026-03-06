package com.example.hotelbooking.repository;

import com.example.hotelbooking.domain.BookingStatus;
import com.example.hotelbooking.domain.Room;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Room r where r.id = :roomId")
    Optional<Room> findByIdForUpdate(@Param("roomId") Long roomId);

    @Query("""
            select r from Room r
            where r.hotel.id = :hotelId
              and r.active = true
              and r.capacity >= :guests
              and not exists (
                  select b.id from Booking b
                  where b.room.id = r.id
                    and b.status in :activeStatuses
                    and b.checkIn < :checkOut
                    and b.checkOut > :checkIn
              )
            """)
    List<Room> findAvailableRooms(
            @Param("hotelId") Long hotelId,
            @Param("guests") int guests,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("activeStatuses") Collection<BookingStatus> activeStatuses
    );
}
