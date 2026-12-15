
package com.abhi_project.book_my_show.seat.dto;

import java.util.List;

public record BulkSeatResponse(

        Long screenId,
        String screenName,
        int totalSeatsCreated,
        List<SeatResponse> seats

) {
}
