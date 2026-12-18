package com.abhi_project.book_my_show.booking.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.abhi_project.book_my_show.booking.entity.Booking;
import com.abhi_project.book_my_show.booking.enums.BookingStatus;

import jakarta.persistence.LockModeType;

@Repository
public interface BookingRepository
        extends JpaRepository<Booking, Long> {

    Optional<Booking> findByIdAndUser_Id(
            Long bookingId,
            Long userId);

    Page<Booking> findByUser_Id(
            Long userId,
            Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT b FROM Booking b
        WHERE b.id = :bookingId
        """)
    Optional<Booking> findByIdForUpdate(
            @Param("bookingId") Long bookingId);

    @Query("""
        SELECT b.id FROM Booking b
        WHERE b.status = :status
        AND b.expiresAt <= :now
        ORDER BY b.expiresAt ASC, b.id ASC
        """)
    List<Long> findExpiredBookingIds(
            @Param("status") BookingStatus status,
            @Param("now") Instant now,
            Pageable pageable);

    @Query("""
        SELECT b.show.id FROM Booking b
        WHERE b.id = :bookingId
        """)
    Optional<Long> findShowIdByBookingId(
            @Param("bookingId") Long bookingId);


    Optional<Booking> findByBookingReference(
        String bookingReference);
}