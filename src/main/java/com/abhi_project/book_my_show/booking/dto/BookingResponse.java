package com.abhi_project.book_my_show.booking.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.abhi_project.book_my_show.booking.enums.BookingStatus;

public record BookingResponse(

    Long id,
    String bookingReference,
    Long userId,
    Long showId,
    String movieTitle,
    String theatreName,
    String screenName,
    Instant showStartTime,
    BookingStatus status,
    BigDecimal totalAmount,
    int totalSeats,
    List<BookingSeatResponse> seats,
    Instant expiresAt,
    Instant createdAt,
    Instant updatedAt

) {
}