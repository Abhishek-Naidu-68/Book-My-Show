package com.abhi_project.book_my_show.payment.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.abhi_project.book_my_show.booking.enums.BookingStatus;
import com.abhi_project.book_my_show.payment.enums.PaymentMethod;
import com.abhi_project.book_my_show.payment.enums.PaymentStatus;

public record PaymentResponse(

    Long id,
    String paymentReference,
    Long bookingId,
    String bookingReference,
    PaymentMethod paymentMethod,
    PaymentStatus status,
    BookingStatus bookingStatus,
    BigDecimal amount,
    String currency,
    String transactionId,
    String failureReason,
    Instant paidAt,
    Instant refundedAt,
    Instant createdAt,
    Instant updatedAt

) {
}