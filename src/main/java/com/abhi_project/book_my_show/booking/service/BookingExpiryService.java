package com.abhi_project.book_my_show.booking.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.abhi_project.book_my_show.booking.entity.Booking;
import com.abhi_project.book_my_show.booking.enums.BookingStatus;
import com.abhi_project.book_my_show.booking.repository.BookingRepository;
import com.abhi_project.book_my_show.booking.repository.BookingSeatRepository;
import com.abhi_project.book_my_show.show.entity.ShowSeat;
import com.abhi_project.book_my_show.show.enums.ShowSeatStatus;
import com.abhi_project.book_my_show.show.repository.ShowRepository;
import com.abhi_project.book_my_show.show.repository.ShowSeatRepository;

@Service
public class BookingExpiryService {

    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;

    public BookingExpiryService(
            BookingRepository bookingRepository,
            BookingSeatRepository bookingSeatRepository,
            ShowRepository showRepository,
            ShowSeatRepository showSeatRepository) {

        this.bookingRepository = bookingRepository;
        this.bookingSeatRepository = bookingSeatRepository;
        this.showRepository = showRepository;
        this.showSeatRepository = showSeatRepository;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public boolean expireBooking(Long bookingId) {

        Long showId = bookingRepository
                .findShowIdByBookingId(bookingId)
                .orElse(null);

        if (showId == null) {
            return false;
        }

        if (showRepository.findByIdForUpdate(showId)
                .isEmpty()) {

            return false;
        }

        Booking booking = bookingRepository
                .findByIdForUpdate(bookingId)
                .orElse(null);

        if (booking == null
                || booking.getStatus()
                    != BookingStatus.PENDING_PAYMENT
                || booking.getExpiresAt()
                    .isAfter(Instant.now())) {

            return false;
        }

        releaseHeldSeats(booking);

        booking.setStatus(BookingStatus.EXPIRED);

        bookingRepository.saveAndFlush(booking);

        return true;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void releaseHeldSeats(Booking booking) {

        List<Long> seatIds = bookingSeatRepository
                .findShowSeatIds(booking.getId());

        if (seatIds.isEmpty()) {
            return;
        }

        List<ShowSeat> showSeats = showSeatRepository
                .findAllByIdsForUpdate(
                        booking.getShow().getId(),
                        seatIds);

        for (ShowSeat showSeat : showSeats) {

            Booking owner = showSeat.getLockedByBooking();

            if (showSeat.getStatus() == ShowSeatStatus.LOCKED
                    && owner != null
                    && owner.getId().equals(booking.getId())) {

                showSeat.setStatus(ShowSeatStatus.AVAILABLE);
                showSeat.setLockedUntil(null);
                showSeat.setLockedByBooking(null);
            }
        }

        showSeatRepository.saveAllAndFlush(showSeats);
    }
}