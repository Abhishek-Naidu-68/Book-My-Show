package com.abhi_project.book_my_show.ticket.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record TicketResponse(

    Long bookingId,
    String bookingReference,
    String movieTitle,
    String theatreName,
    String screenName,
    String cityName,
    Instant showStartTime,
    Instant showEndTime,
    List<String> seats,
    int totalSeats,
    BigDecimal totalAmount,
    String currency,
    String paymentReference,
    Instant issuedAt

) {
}