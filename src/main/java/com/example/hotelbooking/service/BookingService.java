package com.example.hotelbooking.service;

import com.example.hotelbooking.api.dto.BookingResponse;
import com.example.hotelbooking.api.dto.CreateBookingRequest;
import com.example.hotelbooking.domain.Booking;
import com.example.hotelbooking.domain.BookingStatus;
import com.example.hotelbooking.domain.Room;
import com.example.hotelbooking.exception.BadRequestException;
import com.example.hotelbooking.exception.ConflictException;
import com.example.hotelbooking.exception.NotFoundException;
import com.example.hotelbooking.repository.BookingRepository;
import com.example.hotelbooking.repository.RoomRepository;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    private final MeterRegistry meterRegistry;

    @Transactional
    public BookingResponse createBooking(CreateBookingRequest request) {
        validate(request);

        Room room = roomRepository.findByIdForUpdate(request.roomId())
                .orElseThrow(() -> new NotFoundException("Room not found: " + request.roomId()));

        if (!room.isActive()) {
            throw new BadRequestException("Room is inactive");
        }

        if (request.guests() > room.getCapacity()) {
            throw new BadRequestException("Guest count exceeds room capacity");
        }

        boolean overlap = bookingRepository.existsOverlappingBooking(
                room.getId(),
                List.of(BookingStatus.CONFIRMED),
                request.checkIn(),
                request.checkOut()
        );

        if (overlap) {
            meterRegistry.counter("hotel.booking.conflict").increment();
            throw new ConflictException("Room already booked for the selected dates");
        }

        long nights = ChronoUnit.DAYS.between(request.checkIn(), request.checkOut());
        BigDecimal totalPrice = room.getNightlyRate().multiply(BigDecimal.valueOf(nights));

        Booking booking = new Booking();
        booking.setRoom(room);
        booking.setGuestName(request.guestName());
        booking.setGuestEmail(request.guestEmail());
        booking.setCheckIn(request.checkIn());
        booking.setCheckOut(request.checkOut());
        booking.setGuests(request.guests());
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setTotalPrice(totalPrice);

        Booking saved = bookingRepository.save(booking);
        meterRegistry.counter("hotel.booking.created").increment();

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public BookingResponse getBooking(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .map(this::toResponse)
                .orElseThrow(() -> new NotFoundException("Booking not found: " + bookingId));
    }

    @Transactional
    public BookingResponse cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found: " + bookingId));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Booking already cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        meterRegistry.counter("hotel.booking.cancelled").increment();
        return toResponse(booking);
    }

    private void validate(CreateBookingRequest request) {
        if (!request.checkIn().isBefore(request.checkOut())) {
            throw new BadRequestException("checkIn must be before checkOut");
        }
    }

    private BookingResponse toResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getRoom().getId(),
                booking.getRoom().getHotel().getName(),
                booking.getRoom().getHotel().getCity(),
                booking.getGuestName(),
                booking.getGuestEmail(),
                booking.getCheckIn(),
                booking.getCheckOut(),
                booking.getGuests(),
                booking.getStatus().name(),
                booking.getTotalPrice()
        );
    }
}
