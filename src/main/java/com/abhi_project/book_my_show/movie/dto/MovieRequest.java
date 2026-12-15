
package com.abhi_project.book_my_show.movie.dto;

import java.time.LocalDate;

import com.abhi_project.book_my_show.movie.enums.Certificate;
import com.abhi_project.book_my_show.movie.enums.Genre;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MovieRequest(

        @NotBlank(message = "Movie title is required")
        @Size(min = 1, max = 200, message = "Title must contain 1 to 200 characters")
        String title,

        @NotBlank(message = "Description is required")
        @Size(max = 5000, message = "Description cannot exceed 5000 characters")
        String description,

        @NotNull(message = "Duration is required")
        @Min(value = 1, message = "Duration must be at least 1 minute")
        @Max(value = 600, message = "Duration cannot exceed 600 minutes")
        Integer durationMinutes,

        @NotNull(message = "Release date is required")
        LocalDate releaseDate,

        @NotBlank(message = "Language is required")
        @Size(max = 50, message = "Language cannot exceed 50 characters")
        String language,

        @NotNull(message = "Genre is required")
        Genre genre,

        @NotNull(message = "Certificate is required")
        Certificate certificate,

        @Size(max = 2048, message = "Poster URL is too long")
        String posterUrl,

        @Size(max = 2048, message = "Trailer URL is too long")
        String trailerUrl

) {

    public MovieRequest {
        title = title == null ? null : title.strip();
        description = description == null ? null : description.strip();
        language = language == null ? null : language.strip();
        posterUrl = posterUrl == null ? null : posterUrl.strip();
        trailerUrl = trailerUrl == null ? null : trailerUrl.strip();
    }
}
