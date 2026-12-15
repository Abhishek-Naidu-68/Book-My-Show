package com.abhi_project.book_my_show.booking.dto;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record BookingRequest(

    @NotNull
    @Positive
    Long showId,

    @NotEmpty
    @Size(min = 1, max = 6)
    List<@NotNull @Positive Long> showSeatIds

) {
}