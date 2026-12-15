
package com.abhi_project.book_my_show.show.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.abhi_project.book_my_show.seat.enums.SeatType;
import com.abhi_project.book_my_show.show.enums.ShowSeatStatus;

public record ShowSeatResponse(

    Long id,

    Long showId,
    Long seatId,

    String rowLabel,
    Integer seatNumber,
    String seatLabel,

    SeatType seatType,

    BigDecimal price,

    ShowSeatStatus status,

    Instant lockedUntil,

    boolean bookingAvailable

) {
}
