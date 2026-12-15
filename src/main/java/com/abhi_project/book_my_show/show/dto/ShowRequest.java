
package com.abhi_project.book_my_show.show.dto;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ShowRequest(

    @NotNull(message = "Movie ID is required")
    @Positive(message = "Movie ID must be positive")
    Long movieId,

    @NotNull(message = "Screen ID is required")
    @Positive(message = "Screen ID must be positive")
    Long screenId,

    @NotNull(message = "Start time is required")
    @Future(message = "Show start time must be in the future")
    Instant startTime,

    @NotNull(message = "Silver price is required")
    @DecimalMin(value = "0.01")
    @Digits(integer = 8, fraction = 2)
    BigDecimal silverPrice,

    @NotNull(message = "Gold price is required")
    @DecimalMin(value = "0.01")
    @Digits(integer = 8, fraction = 2)
    BigDecimal goldPrice,

    @NotNull(message = "Platinum price is required")
    @DecimalMin(value = "0.01")
    @Digits(integer = 8, fraction = 2)
    BigDecimal platinumPrice

) {
}
