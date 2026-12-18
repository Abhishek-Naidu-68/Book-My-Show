package com.abhi_project.book_my_show.ticket.dto;

import java.time.Instant;
import java.util.List;

import com.abhi_project.book_my_show.booking.enums.BookingStatus;

public record TicketVerificationResponse(

    String bookingReference,
    boolean valid,
    BookingStatus bookingStatus,
    Long showId,
    Instant showStartTime,
    Instant showEndTime,
    List<String> seats,
    String message

) {
}