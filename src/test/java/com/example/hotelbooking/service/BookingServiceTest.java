package com.example.hotelbooking.service;

import com.example.hotelbooking.api.dto.CreateBookingRequest;
import com.example.hotelbooking.domain.Booking;
import com.example.hotelbooking.domain.Hotel;
import com.example.hotelbooking.domain.Room;
import com.example.hotelbooking.exception.ConflictException;
import com.example.hotelbooking.repository.BookingRepository;
import com.example.hotelbooking.repository.RoomRepository;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private BookingRepository bookingRepository;

    private BookingService bookingService;

    @BeforeEach
    void setUp() {
        bookingService = new BookingService(roomRepository, bookingRepository, new SimpleMeterRegistry());
    }

    @Test
    void shouldCreateBookingSuccessfully() {
        Hotel hotel = new Hotel();
        hotel.setId(1L);
        hotel.setName("Ocean View");
        hotel.setCity("Goa");

        Room room = new Room();
        room.setId(101L);
        room.setHotel(hotel);
        room.setCapacity(2);
        room.setActive(true);
        room.setNightlyRate(new BigDecimal("3500.00"));

        CreateBookingRequest request = new CreateBookingRequest(
                101L,
                "Kiddo",
                "kiddo@example.com",
                LocalDate.of(2026, 4, 10),
                LocalDate.of(2026, 4, 12),
                2
        );

        when(roomRepository.findByIdForUpdate(101L)).thenReturn(Optional.of(room));
        when(bookingRepository.existsOverlappingBooking(anyLong(), anyList(), any(), any())).thenReturn(false);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking booking = invocation.getArgument(0);
            booking.setId(999L);
            return booking;
        });

        var response = bookingService.createBooking(request);

        assertEquals(999L, response.bookingId());
        assertEquals("CONFIRMED", response.status());
        assertEquals(new BigDecimal("7000.00"), response.totalPrice());
    }

    @Test
    void shouldRejectDoubleBooking() {
        Hotel hotel = new Hotel();
        hotel.setId(1L);
        hotel.setName("Ocean View");
        hotel.setCity("Goa");

        Room room = new Room();
        room.setId(101L);
        room.setHotel(hotel);
        room.setCapacity(2);
        room.setActive(true);
        room.setNightlyRate(new BigDecimal("3500.00"));

        CreateBookingRequest request = new CreateBookingRequest(
                101L,
                "Kiddo",
                "kiddo@example.com",
                LocalDate.of(2026, 4, 10),
                LocalDate.of(2026, 4, 12),
                2
        );

        when(roomRepository.findByIdForUpdate(101L)).thenReturn(Optional.of(room));
        when(bookingRepository.existsOverlappingBooking(anyLong(), anyList(), any(), any())).thenReturn(true);

        assertThrows(ConflictException.class, () -> bookingService.createBooking(request));
        verify(bookingRepository, never()).save(any());
    }
}
