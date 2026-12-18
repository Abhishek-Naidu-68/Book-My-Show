package com.abhi_project.book_my_show.payment.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.abhi_project.book_my_show.payment.entity.Payment;
import com.abhi_project.book_my_show.payment.enums.PaymentStatus;

import jakarta.persistence.LockModeType;

@Repository
public interface PaymentRepository
        extends JpaRepository<Payment, Long> {

    Optional<Payment> findByBooking_IdAndIdempotencyKey(
            Long bookingId,
            String idempotencyKey);

    Optional<Payment> findByIdAndBooking_User_Id(
            Long paymentId,
            Long userId);

    List<Payment> findByBooking_IdOrderByIdDesc(
            Long bookingId);

    Page<Payment> findByBooking_User_Id(
            Long userId,
            Pageable pageable);

    boolean existsByBooking_IdAndStatus(
            Long bookingId,
            PaymentStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT p FROM Payment p
        WHERE p.booking.id = :bookingId
        AND p.status = :status
        """)
    Optional<Payment> findByBookingAndStatusForUpdate(
            @Param("bookingId") Long bookingId,
            @Param("status") PaymentStatus status);
}