
package com.abhi_project.book_my_show.seat.dto;

import java.util.Locale;

import com.abhi_project.book_my_show.seat.enums.SeatType;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record BulkSeatRowRequest(

        @NotBlank(message = "Row label is required")
        @Pattern(
            regexp = "[A-Z]{1,10}",
            message = "Row label must contain 1 to 10 letters"
        )
        String rowLabel,

        @NotNull(message = "Seat count is required")
        @Positive(message = "Seat count must be positive")
        @Max(value = 100, message = "Seat count cannot exceed 100 per row")
        Integer seatCount,

        @NotNull(message = "Seat type is required")
        SeatType seatType

) {

    public BulkSeatRowRequest {
        rowLabel = rowLabel == null
                ? null
                : rowLabel.strip().toUpperCase(Locale.ROOT);
    }
}
