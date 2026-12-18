package com.abhi_project.book_my_show.payment.dto;

import com.abhi_project.book_my_show.payment.enums.PaymentMethod;
import com.abhi_project.book_my_show.payment.enums.PaymentOutcome;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PaymentRequest(

    @NotNull
    @Positive
    Long bookingId,

    @NotNull
    PaymentMethod paymentMethod,

    @NotNull
    PaymentOutcome simulatedOutcome

) {
}