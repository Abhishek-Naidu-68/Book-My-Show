
package com.abhi_project.book_my_show.seat.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record BulkSeatRequest(

        @NotNull(message = "Screen ID is required")
        @Positive(message = "Screen ID must be positive")
        Long screenId,

        @NotEmpty(message = "At least one row is required")
        @Size(max = 50, message = "Cannot generate more than 50 rows per request")
        List<@NotNull(message = "Row cannot be null")
             @Valid BulkSeatRowRequest> rows

) {
}
