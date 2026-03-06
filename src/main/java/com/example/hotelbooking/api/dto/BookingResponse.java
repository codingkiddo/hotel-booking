package com.example.hotelbooking.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BookingResponse(
        Long bookingId,
        Long roomId,
        String hotelName,
        String city,
        String guestName,
        String guestEmail,
        LocalDate checkIn,
        LocalDate checkOut,
        int guests,
        String status,
        BigDecimal totalPrice
) {
}
