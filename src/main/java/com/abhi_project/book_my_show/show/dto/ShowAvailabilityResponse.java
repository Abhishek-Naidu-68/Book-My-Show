
package com.abhi_project.book_my_show.show.dto;

import java.math.BigDecimal;

import com.abhi_project.book_my_show.show.enums.ShowStatus;

public record ShowAvailabilityResponse(

    Long showId,

    ShowStatus showStatus,

    long totalSeats,

    long availableSeats,
    long lockedSeats,
    long bookedSeats,
    long blockedSeats,

    long bookableSeats,

    boolean bookingAvailable,

    BigDecimal maximumRevenue,
    BigDecimal bookedSeatValue

) {
}
