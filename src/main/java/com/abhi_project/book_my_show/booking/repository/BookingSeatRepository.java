package com.abhi_project.book_my_show.booking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.abhi_project.book_my_show.booking.entity.BookingSeat;

@Repository
public interface BookingSeatRepository
        extends JpaRepository<BookingSeat, Long> {

    @EntityGraph(attributePaths = {
        "showSeat",
        "showSeat.seat"
    })
    List<BookingSeat> findByBooking_IdOrderByIdAsc(
            Long bookingId);

    @Query("""
        SELECT bs.showSeat.id FROM BookingSeat bs
        WHERE bs.booking.id = :bookingId
        ORDER BY bs.showSeat.id
        """)
    List<Long> findShowSeatIds(
            @Param("bookingId") Long bookingId);
}