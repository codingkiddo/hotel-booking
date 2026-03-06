package com.example.hotelbooking.api.dto;

public record HotelSearchResponse(
        Long hotelId,
        String hotelName,
        String city,
        long availableRooms
) {
}
