package com.abhi_project.book_my_show.movie.service;
import java.time.LocalDate;

import com.abhi_project.book_my_show.common.dto.PageResponse;
import com.abhi_project.book_my_show.movie.dto.MovieRequest;
import com.abhi_project.book_my_show.movie.dto.MovieResponse;
import com.abhi_project.book_my_show.movie.enums.Certificate;
import com.abhi_project.book_my_show.movie.enums.Genre;

public interface MovieService {

    PageResponse<MovieResponse> searchMovies(
        String title,
        String language,
        Genre genre,
        Certificate certificate,
        LocalDate fromDate,
        LocalDate toDate,
        Boolean active,
        int page,
        int size,
        String sortBy,
        String direction
);

    MovieResponse createMovie(MovieRequest request);

    MovieResponse getMovieById(Long id);

    PageResponse<MovieResponse> getAllMovies(
            int page, int size, String sortBy, String direction);

    MovieResponse updateMovie(Long id, MovieRequest request);

    void deleteMovie(Long id);

    PageResponse<MovieResponse> getActiveMovies(
            int page, int size, String sortBy, String direction);

    MovieResponse updateMovieStatus(Long id, boolean active);
}