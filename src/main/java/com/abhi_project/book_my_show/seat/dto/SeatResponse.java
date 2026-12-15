
package com.abhi_project.book_my_show.seat.dto;

import java.time.Instant;

import com.abhi_project.book_my_show.seat.enums.SeatType;

public record SeatResponse(

        Long id,
        String rowLabel,
        Integer seatNumber,
        String seatLabel,
        SeatType seatType,
        Long screenId,
        String screenName,
        Long theatreId,
        String theatreName,
        Long cityId,
        String cityName,
        boolean active,
        boolean available,
        Instant createdAt,
        Instant updatedAt

) {
}
