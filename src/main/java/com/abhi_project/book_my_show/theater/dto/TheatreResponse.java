
package com.abhi_project.book_my_show.theater.dto;

import java.time.Instant;

public record TheatreResponse(

        Long id,
        String name,
        String address,
        String postalCode,

        Long cityId,
        String cityName,
        String state,
        String country,

        boolean active,

        Instant createdAt,
        Instant updatedAt

) {
}
