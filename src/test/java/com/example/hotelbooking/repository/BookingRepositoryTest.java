package com.example.hotelbooking.repository;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.example.hotelbooking.domain.Booking;
import com.example.hotelbooking.domain.BookingStatus;
import com.example.hotelbooking.domain.Hotel;
import com.example.hotelbooking.domain.Room;
import com.example.hotelbooking.domain.RoomType;

@Testcontainers
@DataJpaTest
@TestPropertySource(properties = {
        "spring.sql.init.mode=never",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class BookingRepositoryTest {

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Test
    void shouldDetectOverlappingBooking() {
        Hotel hotel = new Hotel();
        hotel.setName("Ocean View");
        hotel.setCity("Goa");
        hotel.setAddress("Beach Road");
        hotel = hotelRepository.save(hotel);

        Room room = new Room();
        room.setId(1001L);
        room.setHotel(hotel);
        room.setRoomNumber("101");
        room.setRoomType(RoomType.STANDARD);
        room.setCapacity(2);
        room.setNightlyRate(new BigDecimal("3500.00"));
        room.setActive(true);
        room = roomRepository.save(room);

        Booking booking = new Booking();
        booking.setRoom(room);
        booking.setGuestName("A");
        booking.setGuestEmail("a@test.com");
        booking.setCheckIn(LocalDate.of(2026, 5, 1));
        booking.setCheckOut(LocalDate.of(2026, 5, 3));
        booking.setGuests(2);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setTotalPrice(new BigDecimal("7000.00"));
        bookingRepository.save(booking);

        boolean overlap = bookingRepository.existsOverlappingBooking(
                room.getId(),
                List.of(BookingStatus.CONFIRMED),
                LocalDate.of(2026, 5, 2),
                LocalDate.of(2026, 5, 4)
        );

        assertTrue(overlap);
    }
}
