
package com.abhi_project.book_my_show.seat.dto;

import com.abhi_project.book_my_show.seat.enums.SeatType;

import jakarta.validation.constraints.NotNull;

public record SeatUpdateRequest(

        @NotNull(message = "Seat type is required")
        SeatType seatType

) {
}
