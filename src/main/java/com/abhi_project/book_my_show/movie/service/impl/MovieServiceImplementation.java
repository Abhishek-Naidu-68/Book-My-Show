package com.abhi_project.book_my_show.movie.service.impl;

import java.time.LocalDate;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.abhi_project.book_my_show.common.dto.PageResponse;
import com.abhi_project.book_my_show.common.exception.ResourceConflictException;
import com.abhi_project.book_my_show.common.exception.ResourceNotFoundException;
import com.abhi_project.book_my_show.movie.dto.MovieRequest;
import com.abhi_project.book_my_show.movie.dto.MovieResponse;
import com.abhi_project.book_my_show.movie.entity.Movie;
import com.abhi_project.book_my_show.movie.enums.Certificate;
import com.abhi_project.book_my_show.movie.enums.Genre;
import com.abhi_project.book_my_show.movie.mapper.MovieMapper;
import com.abhi_project.book_my_show.movie.repository.MovieRepository;
import com.abhi_project.book_my_show.movie.service.MovieService;
import com.abhi_project.book_my_show.movie.specification.MovieSpecification;

@Service
public class MovieServiceImplementation implements MovieService {

    private final MovieRepository movieRepository;
    private final MovieMapper movieMapper;

    public MovieServiceImplementation(
            MovieRepository movieRepository,
            MovieMapper movieMapper) {

        this.movieRepository = movieRepository;
        this.movieMapper = movieMapper;
    }

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "title",
            "releaseDate",
            "durationMinutes",
            "language",
            "createdAt",
            "updatedAt"
    );

    @Override
    @Transactional
    public MovieResponse createMovie(MovieRequest request) {

        boolean movieExists = movieRepository
                .existsByTitleIgnoreCaseAndLanguageIgnoreCaseAndReleaseDate(
                        request.title(),
                        request.language(),
                        request.releaseDate()
                );

        if (movieExists) {
            throw new ResourceConflictException(
                    "Movie already exists: " + request.title()
            );
        }

        Movie movie = movieMapper.toEntity(request);

        Movie savedMovie = movieRepository.save(movie);

        return movieMapper.toResponse(savedMovie);
    }

    @Override
    @Transactional(readOnly = true)
    public MovieResponse getMovieById(Long id) {

        Movie movie = findMovieById(id);

        return movieMapper.toResponse(movie);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<MovieResponse> getAllMovies(
            int page, int size, String sortBy, String direction) {

        Pageable pageable = buildPageable(
                page, size, sortBy, direction
        );

        Page<MovieResponse> moviePage = movieRepository
                .findAll(pageable)
                .map(movieMapper::toResponse);

        return PageResponse.from(moviePage);
    }

    @Override
    @Transactional
    public MovieResponse updateMovie(Long id, MovieRequest request) {

        Movie movie = findMovieById(id);

        boolean movieExists = movieRepository
                .existsByTitleIgnoreCaseAndLanguageIgnoreCaseAndReleaseDateAndIdNot(
                        request.title(),
                        request.language(),
                        request.releaseDate(),
                        id
                );

        if (movieExists) {
            throw new ResourceConflictException(
                    "Movie already exists: " + request.title()
            );
        }

        movieMapper.updateEntity(request, movie);

        movieRepository.flush();

        return movieMapper.toResponse(movie);
    }

    @Override
    @Transactional
    public void deleteMovie(Long id) {

        Movie movie = findMovieById(id);

        movie.setActive(false);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<MovieResponse> getActiveMovies(
            int page, int size, String sortBy, String direction) {

        Pageable pageable = buildPageable(
                page, size, sortBy, direction
        );

        Page<MovieResponse> moviePage = movieRepository
                .findByActiveTrue(pageable)
                .map(movieMapper::toResponse);

        return PageResponse.from(moviePage);
    }

    @Override
    @Transactional
    public MovieResponse updateMovieStatus(Long id, boolean active) {

        Movie movie = findMovieById(id);

        movie.setActive(active);

        movieRepository.flush();

        return movieMapper.toResponse(movie);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<MovieResponse> searchMovies(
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
            String direction) {

        if (fromDate != null && toDate != null
                && fromDate.isAfter(toDate)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "From date cannot be after to date"
            );
        }

        Pageable pageable = buildPageable(
                page, size, sortBy, direction
        );

        Specification<Movie> specification =
                MovieSpecification.hasTitle(title)
                        .and(MovieSpecification.hasLanguage(language))
                        .and(MovieSpecification.hasGenre(genre))
                        .and(MovieSpecification.hasCertificate(certificate))
                        .and(MovieSpecification.releasedFrom(fromDate))
                        .and(MovieSpecification.releasedUntil(toDate))
                        .and(MovieSpecification.isActive(active));

        Page<MovieResponse> moviePage = movieRepository
                .findAll(specification, pageable)
                .map(movieMapper::toResponse);

        return PageResponse.from(moviePage);
    }
    
    private Movie findMovieById(Long id) {

        return movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Movie not found with id: " + id
                ));
    }

    private Pageable buildPageable(
            int page, int size, String sortBy, String direction) {

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and 100"
            );
        }

        if (sortBy == null || !ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sort field: " + sortBy
            );
        }

        if (!"asc".equalsIgnoreCase(direction)
                && !"desc".equalsIgnoreCase(direction)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sort direction must be asc or desc"
            );
        }

        Sort sort = Sort.by(
                Sort.Direction.fromString(direction),
                sortBy
        );

        if (!"id".equals(sortBy)) {
            sort = sort.and(Sort.by("id").ascending());
        }

        return PageRequest.of(page, size, sort);
    }
}
