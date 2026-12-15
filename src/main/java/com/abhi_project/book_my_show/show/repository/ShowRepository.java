
package com.abhi_project.book_my_show.show.repository;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.abhi_project.book_my_show.show.entity.Show;
import com.abhi_project.book_my_show.show.enums.ShowStatus;

import jakarta.persistence.LockModeType;

@Repository
public interface ShowRepository
        extends JpaRepository<Show, Long> {

    @Query("""
        SELECT COUNT(s)
        FROM Show s
        WHERE s.screen.id = :screenId
        AND s.status <> :cancelledStatus
        AND s.startTime < :endBoundary
        AND s.endTime > :startBoundary
        """)
    long countOverlappingShows(
            @Param("screenId") Long screenId,
            @Param("startBoundary") Instant startBoundary,
            @Param("endBoundary") Instant endBoundary,
            @Param("cancelledStatus") ShowStatus cancelledStatus
    );

    @Query("""
        SELECT COUNT(s)
        FROM Show s
        WHERE s.screen.id = :screenId
        AND s.id <> :showId
        AND s.status <> :cancelledStatus
        AND s.startTime < :endBoundary
        AND s.endTime > :startBoundary
        """)
    long countOverlappingShowsExcludingCurrent(
            @Param("screenId") Long screenId,
            @Param("showId") Long showId,
            @Param("startBoundary") Instant startBoundary,
            @Param("endBoundary") Instant endBoundary,
            @Param("cancelledStatus") ShowStatus cancelledStatus
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Show s WHERE s.id = :showId")
    Optional<Show> findByIdForUpdate(
            @Param("showId") Long showId
    );

    @Override
    @EntityGraph(attributePaths = {
        "movie",
        "screen",
        "screen.theatre",
        "screen.theatre.city"
    })
    Page<Show> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {
        "movie",
        "screen",
        "screen.theatre",
        "screen.theatre.city"
    })
    Page<Show> findByMovie_Id(
            Long movieId,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {
        "movie",
        "screen",
        "screen.theatre",
        "screen.theatre.city"
    })
    Page<Show> findByScreen_Id(
            Long screenId,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {
        "movie",
        "screen",
        "screen.theatre",
        "screen.theatre.city"
    })
    @Query("""
        SELECT s FROM Show s
        WHERE (:movieId IS NULL OR s.movie.id = :movieId)
        AND (:cityId IS NULL OR s.screen.theatre.city.id = :cityId)
        AND (:theatreId IS NULL OR s.screen.theatre.id = :theatreId)
        AND (:screenId IS NULL OR s.screen.id = :screenId)
        AND (:status IS NULL OR s.status = :status)
        AND s.startTime >= :fromTime
        AND s.startTime < :toTime
        """)
    Page<Show> searchShows(
            @Param("movieId") Long movieId,
            @Param("cityId") Long cityId,
            @Param("theatreId") Long theatreId,
            @Param("screenId") Long screenId,
            @Param("status") ShowStatus status,
            @Param("fromTime") Instant fromTime,
            @Param("toTime") Instant toTime,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {
        "movie",
        "screen",
        "screen.theatre",
        "screen.theatre.city"
    })
    @Query("""
        SELECT s FROM Show s
        WHERE s.status = :status
        AND s.startTime > :currentTime
        AND s.movie.active = true
        AND s.screen.active = true
        AND s.screen.theatre.active = true
        AND s.screen.theatre.city.active = true
        """)
    Page<Show> findBookableShows(
            @Param("status") ShowStatus status,
            @Param("currentTime") Instant currentTime,
            Pageable pageable
    );
}
