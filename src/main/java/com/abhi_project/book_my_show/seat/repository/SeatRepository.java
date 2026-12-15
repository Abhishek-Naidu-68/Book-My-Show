package com.abhi_project.book_my_show.seat.repository;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.abhi_project.book_my_show.seat.entity.Seat;
import com.abhi_project.book_my_show.seat.enums.SeatType;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {

    boolean existsByScreen_IdAndRowLabelAndSeatNumber(
            Long screenId,
            String rowLabel,
            Integer seatNumber);

    @Override
    @EntityGraph(attributePaths = {
            "screen",
            "screen.theatre",
            "screen.theatre.city"
    })
    Page<Seat> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {
            "screen",
            "screen.theatre",
            "screen.theatre.city"
    })
    List<Seat> findByScreen_IdOrderByRowLabelAscSeatNumberAsc(
            Long screenId);

    @EntityGraph(attributePaths = {
            "screen",
            "screen.theatre",
            "screen.theatre.city"
    })
    List<Seat> findByScreen_IdAndActiveTrueOrderByRowLabelAscSeatNumberAsc(
            Long screenId);

    @EntityGraph(attributePaths = {
            "screen",
            "screen.theatre",
            "screen.theatre.city"
    })
    List<Seat> findByScreen_IdAndSeatTypeOrderByRowLabelAscSeatNumberAsc(
            Long screenId,
            SeatType seatType);

    long countByScreen_Id(Long screenId);

    long countByScreen_IdAndActiveTrue(Long screenId);

    long countByScreen_IdAndSeatType(
            Long screenId,
            SeatType seatType);

    List<Seat> findByScreen_IdAndRowLabelIn(
            Long screenId,
            List<String> rowLabels);
}
