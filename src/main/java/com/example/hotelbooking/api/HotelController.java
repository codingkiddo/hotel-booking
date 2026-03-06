package com.example.hotelbooking.api;

import com.example.hotelbooking.api.dto.AvailableRoomResponse;
import com.example.hotelbooking.api.dto.HotelSearchResponse;
import com.example.hotelbooking.service.HotelService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/hotels")
@RequiredArgsConstructor
public class HotelController {

    private HotelService hotelService;

    @GetMapping("/search")
    public List<HotelSearchResponse> searchHotels(
            @RequestParam String city,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
            @RequestParam int guests
    ) {
        return hotelService.searchHotels(city, checkIn, checkOut, guests);
    }

    @GetMapping("/{hotelId}/rooms/available")
    public List<AvailableRoomResponse> availableRooms(
            @PathVariable Long hotelId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
            @RequestParam int guests
    ) {
        return hotelService.availableRooms(hotelId, checkIn, checkOut, guests);
    }
}
