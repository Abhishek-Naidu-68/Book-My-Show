
package com.abhi_project.book_my_show.show.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.abhi_project.book_my_show.show.entity.ShowSeat;
import com.abhi_project.book_my_show.show.enums.ShowSeatStatus;

import jakarta.persistence.LockModeType;

@Repository
public interface ShowSeatRepository
        extends JpaRepository<ShowSeat, Long> {

    @EntityGraph(attributePaths = {"seat"})
    List<ShowSeat>
        findByShow_IdOrderBySeat_RowLabelAscSeat_SeatNumberAsc(
            Long showId
        );

    @EntityGraph(attributePaths = {"seat"})
    List<ShowSeat>
        findByShow_IdAndStatusOrderBySeat_RowLabelAscSeat_SeatNumberAsc(
            Long showId,
            ShowSeatStatus status
        );

    long countByShow_Id(Long showId);

    long countByShow_IdAndStatus(
            Long showId,
            ShowSeatStatus status
    );

    boolean existsByShow_IdAndStatusIn(
            Long showId,
            List<ShowSeatStatus> statuses
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT ss FROM ShowSeat ss
        WHERE ss.show.id = :showId
        AND ss.id = :showSeatId
        """)
    Optional<ShowSeat> findByIdForUpdate(
            @Param("showId") Long showId,
            @Param("showSeatId") Long showSeatId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT ss FROM ShowSeat ss
        WHERE ss.show.id = :showId
        AND ss.id IN :showSeatIds
        ORDER BY ss.id
        """)
    List<ShowSeat> findAllByIdsForUpdate(
            @Param("showId") Long showId,
            @Param("showSeatIds") List<Long> showSeatIds
    );
}
