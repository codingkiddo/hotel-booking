package com.example.hotelbooking.api.dto;

import java.math.BigDecimal;

public record AvailableRoomResponse(
        Long roomId,
        String roomNumber,
        String roomType,
        int capacity,
        BigDecimal nightlyRate
) {
}
