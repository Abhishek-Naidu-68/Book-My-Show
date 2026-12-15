package com.abhi_project.book_my_show.booking.scheduler;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.abhi_project.book_my_show.booking.enums.BookingStatus;
import com.abhi_project.book_my_show.booking.repository.BookingRepository;
import com.abhi_project.book_my_show.booking.service.BookingExpiryService;

@Component
public class BookingExpiryScheduler {

    private static final Logger logger =
            LoggerFactory.getLogger(
                    BookingExpiryScheduler.class);

    private final BookingRepository bookingRepository;
    private final BookingExpiryService bookingExpiryService;

    public BookingExpiryScheduler(
            BookingRepository bookingRepository,
            BookingExpiryService bookingExpiryService) {

        this.bookingRepository = bookingRepository;
        this.bookingExpiryService = bookingExpiryService;
    }

    @Scheduled(
        fixedDelayString =
            "${app.booking.expiry-check-ms:10000}"
    )
    public void releaseExpiredBookings() {

        List<Long> expiredBookingIds =
                bookingRepository.findExpiredBookingIds(
                        BookingStatus.PENDING_PAYMENT,
                        Instant.now(),
                        PageRequest.of(0, 100));

        for (Long bookingId : expiredBookingIds) {

            try {

                boolean expired =
                        bookingExpiryService
                                .expireBooking(bookingId);

                if (expired) {

                    logger.info(
                            "Booking {} expired. Seats released.",
                            bookingId);
                }

            } catch (Exception ex) {

                logger.error(
                        "Failed to expire booking {}",
                        bookingId,
                        ex);
            }
        }
    }
}