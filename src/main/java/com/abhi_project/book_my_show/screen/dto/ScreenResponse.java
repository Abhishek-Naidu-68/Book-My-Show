
package com.abhi_project.book_my_show.screen.dto;

import java.time.Instant;

import com.abhi_project.book_my_show.screen.enums.ScreenType;

public record ScreenResponse(

        Long id,
        String name,
        ScreenType screenType,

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
