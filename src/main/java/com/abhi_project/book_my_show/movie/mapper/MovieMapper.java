
package com.abhi_project.book_my_show.movie.mapper;

import org.springframework.stereotype.Component;

import com.abhi_project.book_my_show.movie.dto.MovieRequest;
import com.abhi_project.book_my_show.movie.dto.MovieResponse;
import com.abhi_project.book_my_show.movie.entity.Movie;

@Component
public class MovieMapper {

    public Movie toEntity(MovieRequest request) {

        return new Movie(
                request.title(),
                request.description(),
                request.durationMinutes(),
                request.releaseDate(),
                request.language(),
                request.genre(),
                request.certificate(),
                request.posterUrl(),
                request.trailerUrl()
        );
    }

    public MovieResponse toResponse(Movie movie) {

        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDescription(),
                movie.getDurationMinutes(),
                movie.getReleaseDate(),
                movie.getLanguage(),
                movie.getGenre(),
                movie.getCertificate(),
                movie.getPosterUrl(),
                movie.getTrailerUrl(),
                movie.isActive(),
                movie.getCreatedAt(),
                movie.getUpdatedAt()
        );
    }

    public void updateEntity(MovieRequest request, Movie movie) {

        movie.setTitle(request.title());
        movie.setDescription(request.description());
        movie.setDurationMinutes(request.durationMinutes());
        movie.setReleaseDate(request.releaseDate());
        movie.setLanguage(request.language());
        movie.setGenre(request.genre());
        movie.setCertificate(request.certificate());
        movie.setPosterUrl(request.posterUrl());
        movie.setTrailerUrl(request.trailerUrl());
    }
}
