package com.abhi_project.book_my_show.cancellation.service;

import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.abhi_project.book_my_show.booking.entity.Booking;
import com.abhi_project.book_my_show.booking.enums.BookingStatus;
import com.abhi_project.book_my_show.booking.repository.BookingRepository;
import com.abhi_project.book_my_show.booking.repository.BookingSeatRepository;
import com.abhi_project.book_my_show.cancellation.dto.CancellationResponse;
import com.abhi_project.book_my_show.common.exception.ResourceConflictException;
import com.abhi_project.book_my_show.common.exception.ResourceNotFoundException;
import com.abhi_project.book_my_show.payment.entity.Payment;
import com.abhi_project.book_my_show.payment.enums.PaymentStatus;
import com.abhi_project.book_my_show.payment.repository.PaymentRepository;
import com.abhi_project.book_my_show.show.entity.Show;
import com.abhi_project.book_my_show.show.entity.ShowSeat;
import com.abhi_project.book_my_show.show.enums.ShowSeatStatus;
import com.abhi_project.book_my_show.show.enums.ShowStatus;
import com.abhi_project.book_my_show.show.repository.ShowRepository;
import com.abhi_project.book_my_show.show.repository.ShowSeatRepository;
import com.abhi_project.book_my_show.user.entity.User;
import com.abhi_project.book_my_show.user.repository.UserRepository;

@Service
public class CancellationServiceImplementation
        implements CancellationService {

    private final BookingRepository bookingRepository;

    private final BookingSeatRepository bookingSeatRepository;

    private final PaymentRepository paymentRepository;

    private final ShowRepository showRepository;

    private final ShowSeatRepository showSeatRepository;

    private final UserRepository userRepository;

    private final long cancellationCutoffMinutes;

    private final boolean simulationEnabled;

    public CancellationServiceImplementation(
            BookingRepository bookingRepository,
            BookingSeatRepository bookingSeatRepository,
            PaymentRepository paymentRepository,
            ShowRepository showRepository,
            ShowSeatRepository showSeatRepository,
            UserRepository userRepository,

            @Value("${app.cancellation.cutoff-minutes:60}")
            long cancellationCutoffMinutes,

            @Value("${app.payment.simulation-enabled:false}")
            boolean simulationEnabled) {

        if (cancellationCutoffMinutes < 0
                || cancellationCutoffMinutes > 10080) {

            throw new IllegalArgumentException(
                    "Cancellation cutoff must be "
                    + "between 0 and 10080 minutes");
        }

        this.bookingRepository = bookingRepository;
        this.bookingSeatRepository = bookingSeatRepository;
        this.paymentRepository = paymentRepository;
        this.showRepository = showRepository;
        this.showSeatRepository = showSeatRepository;
        this.userRepository = userRepository;
        this.cancellationCutoffMinutes =
                cancellationCutoffMinutes;
        this.simulationEnabled = simulationEnabled;
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public CancellationResponse cancelConfirmedBooking(
            String email,
            Long bookingId) {

        User user = findActiveUser(email);

        Long showId = bookingRepository
                .findShowIdByBookingId(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"));

        // Lock order: Show -> Booking -> ShowSeats -> Payment

        Show show = showRepository
                .findByIdForUpdate(showId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Show not found"));

        Booking booking = bookingRepository
                .findByIdForUpdate(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"));

        validateOwnership(booking, user);

        // Return existing refund for repeated cancellation.

        if (booking.getStatus()
                == BookingStatus.CANCELLED) {

            Payment refundedPayment =
                    findRefundedPayment(booking.getId());

            return buildResponse(
                    booking,
                    refundedPayment,
                    "Booking already cancelled and refunded");
        }

        if (booking.getStatus()
                != BookingStatus.CONFIRMED) {

            throw new ResourceConflictException(
                    "Only confirmed bookings can be "
                    + "cancelled through this endpoint");
        }

        if (!simulationEnabled) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Simulated refunds are disabled");
        }

        validateCancellationEligibility(show);

        List<Long> showSeatIds = bookingSeatRepository
                .findShowSeatIds(booking.getId());

        if (showSeatIds.isEmpty()) {

            throw new ResourceConflictException(
                    "Booking contains no seats");
        }

        List<ShowSeat> showSeats = showSeatRepository
                .findAllByIdsForUpdate(
                        showId,
                        showSeatIds);

        if (showSeats.size() != showSeatIds.size()) {

            throw new ResourceConflictException(
                    "Booking seat information is invalid");
        }

        for (ShowSeat showSeat : showSeats) {

            if (showSeat.getStatus()
                    != ShowSeatStatus.BOOKED
                    || showSeat.getLockedByBooking() != null
                    || showSeat.getLockedUntil() != null) {

                throw new ResourceConflictException(
                        "Booked seat state is inconsistent: "
                        + showSeat.getSeat().getSeatLabel());
            }
        }

        Payment payment = paymentRepository
                .findByBookingAndStatusForUpdate(
                        booking.getId(),
                        PaymentStatus.SUCCESS)
                .orElseThrow(() ->
                        new ResourceConflictException(
                                "Successful payment not found"));

        if (paymentRepository.existsByBooking_IdAndStatus(
                booking.getId(),
                PaymentStatus.REFUNDED)) {

            throw new ResourceConflictException(
                    "A refund already exists for this booking");
        }

        if (payment.getAmount().compareTo(
                booking.getTotalAmount()) != 0) {

            throw new ResourceConflictException(
                    "Payment amount does not match "
                    + "the booking amount");
        }

        // Recheck cutoff after acquiring database locks.

        validateCancellationEligibility(show);

        // Process simulated full refund.

        payment.markRefunded();

        paymentRepository.saveAndFlush(payment);

        // Release all seats belonging to the booking.

        for (ShowSeat showSeat : showSeats) {

            showSeat.setStatus(ShowSeatStatus.AVAILABLE);

            showSeat.setLockedUntil(null);

            showSeat.setLockedByBooking(null);
        }

        showSeatRepository.saveAllAndFlush(showSeats);

        // Update booking status.

        booking.setStatus(BookingStatus.CANCELLED);

        bookingRepository.saveAndFlush(booking);

        return buildResponse(
                booking,
                payment,
                "Booking cancelled and full refund "
                + "processed successfully");
    }

    @Override
    @Transactional(readOnly = true)
    public CancellationResponse getCancellationDetails(
            String email,
            Long bookingId) {

        User user = findActiveUser(email);

        Booking booking = bookingRepository
                .findByIdAndUser_Id(
                        bookingId,
                        user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"));

        if (booking.getStatus()
                != BookingStatus.CANCELLED) {

            throw new ResourceConflictException(
                    "Booking has not been cancelled");
        }

        Payment payment =
                findRefundedPayment(booking.getId());

        return buildResponse(
                booking,
                payment,
                "Cancellation and refund details "
                + "retrieved successfully");
    }

    private void validateCancellationEligibility(
            Show show) {

        Instant now = Instant.now();

        if (show.getStatus() == ShowStatus.CANCELLED
                || show.getStatus() == ShowStatus.IN_PROGRESS
                || show.getStatus() == ShowStatus.COMPLETED
                || !show.getStartTime().isAfter(now)) {

            throw new ResourceConflictException(
                    "Cancellation is not available "
                    + "for this show");
        }

        Instant cancellationDeadline =
                show.getStartTime().minusSeconds(
                        cancellationCutoffMinutes * 60);

        if (now.isAfter(cancellationDeadline)) {

            throw new ResourceConflictException(
                    "Cancellation is allowed only until "
                    + cancellationCutoffMinutes
                    + " minutes before the show starts");
        }
    }

    private Payment findRefundedPayment(
            Long bookingId) {

        return paymentRepository
                .findByBooking_IdOrderByIdDesc(bookingId)
                .stream()
                .filter(payment ->
                        payment.getStatus()
                                == PaymentStatus.REFUNDED)
                .findFirst()
                .orElseThrow(() ->
                        new ResourceConflictException(
                                "Booking has no completed refund"));
    }

    private void validateOwnership(
            Booking booking,
            User user) {

        if (!booking.getUser().getId()
                .equals(user.getId())) {

            throw new ResourceNotFoundException(
                    "Booking not found");
        }
    }

    private User findActiveUser(String email) {

        User user = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "User not found"));

        if (!user.isActive()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User account is inactive");
        }

        return user;
    }

    private CancellationResponse buildResponse(
            Booking booking,
            Payment payment,
            String message) {

        int releasedSeats = bookingSeatRepository
                .findShowSeatIds(booking.getId())
                .size();

        return new CancellationResponse(
                booking.getId(),
                booking.getBookingReference(),
                booking.getStatus(),
                payment.getId(),
                payment.getPaymentReference(),
                payment.getPaymentMethod(),
                payment.getStatus(),
                booking.getTotalAmount(),
                payment.getAmount(),
                payment.getCurrency(),
                releasedSeats,
                booking.getUpdatedAt(),
                payment.getRefundedAt(),
                message
        );
    }
}