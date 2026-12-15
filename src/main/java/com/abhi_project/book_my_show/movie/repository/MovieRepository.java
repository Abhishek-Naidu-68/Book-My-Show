package com.abhi_project.book_my_show.movie.repository;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.abhi_project.book_my_show.movie.entity.Movie;

@Repository
public interface MovieRepository extends
        JpaRepository<Movie, Long>,
        JpaSpecificationExecutor<Movie> {

    boolean existsByTitleIgnoreCaseAndLanguageIgnoreCaseAndReleaseDate(
            String title,
            String language,
            LocalDate releaseDate
    );

    boolean existsByTitleIgnoreCaseAndLanguageIgnoreCaseAndReleaseDateAndIdNot(
            String title,
            String language,
            LocalDate releaseDate,
            Long id
    );

    Page<Movie> findByActiveTrue(Pageable pageable);
}