
package com.abhi_project.book_my_show.seat.dto;

public record ScreenCapacityResponse(

        Long screenId,
        String screenName,
        long totalSeats,
        long activeSeats,
        long inactiveSeats,
        long silverSeats,
        long goldSeats,
        long platinumSeats,
        boolean screenAvailable,
        long operationalSeats

) {
}
