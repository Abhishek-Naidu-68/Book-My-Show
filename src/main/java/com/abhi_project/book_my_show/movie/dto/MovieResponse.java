package com.abhi_project.book_my_show.movie.dto;

import java.time.Instant;
import java.time.LocalDate;

import com.abhi_project.book_my_show.movie.enums.Certificate;
import com.abhi_project.book_my_show.movie.enums.Genre;

public record MovieResponse(

        Long id,
        String title,
        String description,
        Integer durationMinutes,
        LocalDate releaseDate,
        String language,
        Genre genre,
        Certificate certificate,
        String posterUrl,
        String trailerUrl,
        boolean active,
        Instant createdAt,
        Instant updatedAt

) {
}