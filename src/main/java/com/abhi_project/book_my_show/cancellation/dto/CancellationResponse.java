package com.abhi_project.book_my_show.cancellation.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.abhi_project.book_my_show.booking.enums.BookingStatus;
import com.abhi_project.book_my_show.payment.enums.PaymentMethod;
import com.abhi_project.book_my_show.payment.enums.PaymentStatus;

public record CancellationResponse(

    Long bookingId,
    String bookingReference,
    BookingStatus bookingStatus,
    Long paymentId,
    String paymentReference,
    PaymentMethod paymentMethod,
    PaymentStatus paymentStatus,
    BigDecimal bookingAmount,
    BigDecimal refundAmount,
    String currency,
    int releasedSeats,
    Instant cancelledAt,
    Instant refundedAt,
    String message

) {
}