package com.example.hotelbooking.service;

import com.example.hotelbooking.api.dto.AvailableRoomResponse;
import com.example.hotelbooking.api.dto.HotelSearchResponse;
import com.example.hotelbooking.domain.BookingStatus;
import com.example.hotelbooking.repository.HotelRepository;
import com.example.hotelbooking.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HotelService {

    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;

    public List<HotelSearchResponse> searchHotels(String city, LocalDate checkIn, LocalDate checkOut, int guests) {
        validateDates(checkIn, checkOut);

        return hotelRepository.findByCityIgnoreCase(city).stream()
                .map(hotel -> new HotelSearchResponse(
                        hotel.getId(),
                        hotel.getName(),
                        hotel.getCity(),
                        roomRepository.findAvailableRooms(
                                hotel.getId(),
                                guests,
                                checkIn,
                                checkOut,
                                List.of(BookingStatus.CONFIRMED)
                        ).size()
                ))
                .filter(item -> item.availableRooms() > 0)
                .toList();
    }

    public List<AvailableRoomResponse> availableRooms(Long hotelId, LocalDate checkIn, LocalDate checkOut, int guests) {
        validateDates(checkIn, checkOut);

        return roomRepository.findAvailableRooms(
                        hotelId,
                        guests,
                        checkIn,
                        checkOut,
                        List.of(BookingStatus.CONFIRMED)
                ).stream()
                .map(room -> new AvailableRoomResponse(
                        room.getId(),
                        room.getRoomNumber(),
                        room.getRoomType().name(),
                        room.getCapacity(),
                        room.getNightlyRate()
                ))
                .toList();
    }

    private void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null || !checkIn.isBefore(checkOut)) {
            throw new IllegalArgumentException("Invalid date range");
        }
    }
}
