
package com.abhi_project.book_my_show.show.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.abhi_project.book_my_show.show.enums.ShowStatus;

public record ShowResponse(

    Long id,

    Long movieId,
    String movieTitle,

    Long screenId,
    String screenName,

    Long theatreId,
    String theatreName,

    Long cityId,
    String cityName,

    Instant startTime,
    Instant endTime,

    ShowStatus status,

    BigDecimal silverPrice,
    BigDecimal goldPrice,
    BigDecimal platinumPrice,

    boolean bookingAvailable,

    Instant createdAt,
    Instant updatedAt

) {
}
