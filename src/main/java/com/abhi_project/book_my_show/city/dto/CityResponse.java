package com.abhi_project.book_my_show.city.dto;

import java.time.Instant;

public record CityResponse(

        Long id,

        String name,

        String state,

        String country,

        boolean active,

        Instant createdAt,

        Instant updatedAt

) {
}