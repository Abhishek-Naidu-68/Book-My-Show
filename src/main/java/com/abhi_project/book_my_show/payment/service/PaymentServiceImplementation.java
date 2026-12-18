package com.abhi_project.book_my_show.payment.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.abhi_project.book_my_show.booking.entity.Booking;
import com.abhi_project.book_my_show.booking.enums.BookingStatus;
import com.abhi_project.book_my_show.booking.repository.BookingRepository;
import com.abhi_project.book_my_show.booking.repository.BookingSeatRepository;
import com.abhi_project.book_my_show.common.dto.PageResponse;
import com.abhi_project.book_my_show.common.exception.ResourceConflictException;
import com.abhi_project.book_my_show.common.exception.ResourceNotFoundException;
import com.abhi_project.book_my_show.payment.dto.PaymentRequest;
import com.abhi_project.book_my_show.payment.dto.PaymentResponse;
import com.abhi_project.book_my_show.payment.entity.Payment;
import com.abhi_project.book_my_show.payment.enums.PaymentOutcome;
import com.abhi_project.book_my_show.payment.enums.PaymentStatus;
import com.abhi_project.book_my_show.payment.mapper.PaymentMapper;
import com.abhi_project.book_my_show.payment.repository.PaymentRepository;
import com.abhi_project.book_my_show.payment.strategy.PaymentStrategy;
import com.abhi_project.book_my_show.payment.strategy.PaymentStrategyFactory;
import com.abhi_project.book_my_show.show.entity.Show;
import com.abhi_project.book_my_show.show.entity.ShowSeat;
import com.abhi_project.book_my_show.show.enums.ShowSeatStatus;
import com.abhi_project.book_my_show.show.enums.ShowStatus;
import com.abhi_project.book_my_show.show.repository.ShowRepository;
import com.abhi_project.book_my_show.show.repository.ShowSeatRepository;
import com.abhi_project.book_my_show.user.entity.User;
import com.abhi_project.book_my_show.user.repository.UserRepository;

@Service
public class PaymentServiceImplementation
        implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final UserRepository userRepository;
    private final PaymentMapper paymentMapper;
    private final PaymentStrategyFactory strategyFactory;
    private final boolean simulationEnabled;

    public PaymentServiceImplementation(
            PaymentRepository paymentRepository,
            BookingRepository bookingRepository,
            BookingSeatRepository bookingSeatRepository,
            ShowRepository showRepository,
            ShowSeatRepository showSeatRepository,
            UserRepository userRepository,
            PaymentMapper paymentMapper,
            PaymentStrategyFactory strategyFactory,
            @Value("${app.payment.simulation-enabled:false}")
            boolean simulationEnabled) {

        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.bookingSeatRepository = bookingSeatRepository;
        this.showRepository = showRepository;
        this.showSeatRepository = showSeatRepository;
        this.userRepository = userRepository;
        this.paymentMapper = paymentMapper;
        this.strategyFactory = strategyFactory;
        this.simulationEnabled = simulationEnabled;
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PaymentResponse processPayment(
            String email,
            String idempotencyKey,
            PaymentRequest request) {

        if (!simulationEnabled) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Simulated payments are disabled");
        }

        User user = findActiveUser(email);

        String normalizedKey =
                validateIdempotencyKey(idempotencyKey);

        Long showId = bookingRepository
                .findShowIdByBookingId(request.bookingId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"));

        // Lock order: Show -> Booking -> ShowSeats

        Show show = showRepository
                .findByIdForUpdate(showId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Show not found"));

        Booking booking = bookingRepository
                .findByIdForUpdate(request.bookingId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"));

        if (!booking.getUser().getId()
                .equals(user.getId())) {

            throw new ResourceNotFoundException(
                    "Booking not found");
        }

        // Idempotency check before booking status validation

        var existingPayment = paymentRepository
                .findByBooking_IdAndIdempotencyKey(
                        booking.getId(),
                        normalizedKey);

        if (existingPayment.isPresent()) {

            Payment previous = existingPayment.get();

            boolean previousSucceeded =
                    previous.getStatus() == PaymentStatus.SUCCESS
                    || previous.getStatus() == PaymentStatus.REFUNDED;

            boolean requestedSuccess =
                    request.simulatedOutcome()
                            == PaymentOutcome.SUCCESS;

            if (previous.getPaymentMethod()
                    != request.paymentMethod()
                    || previousSucceeded != requestedSuccess) {

                throw new ResourceConflictException(
                        "Idempotency key already used "
                        + "with different payment details");
            }

            return paymentMapper.toResponse(previous);
        }

        if (booking.getStatus()
                != BookingStatus.PENDING_PAYMENT) {

            throw new ResourceConflictException(
                    "Booking is not pending payment");
        }

        Instant now = Instant.now();

        if (!booking.getExpiresAt().isAfter(now)) {

            throw new ResourceConflictException(
                    "Booking has expired");
        }

        if (!show.getStartTime().isAfter(now)
                || show.getStatus() == ShowStatus.CANCELLED
                || show.getStatus() == ShowStatus.COMPLETED
                || show.getStatus() == ShowStatus.IN_PROGRESS) {

            throw new ResourceConflictException(
                    "Payment is not available for this show");
        }

        if (paymentRepository.existsByBooking_IdAndStatus(
                booking.getId(),
                PaymentStatus.SUCCESS)) {

            throw new ResourceConflictException(
                    "Booking has already been paid");
        }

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

        now = Instant.now();

        if (!booking.getExpiresAt().isAfter(now)
                || !show.getStartTime().isAfter(now)) {

            throw new ResourceConflictException(
                    "Booking has expired");
        }

        for (ShowSeat showSeat : showSeats) {

            Booking owner = showSeat.getLockedByBooking();

            if (showSeat.getStatus() != ShowSeatStatus.LOCKED
                    || owner == null
                    || !owner.getId().equals(booking.getId())
                    || showSeat.getLockedUntil() == null
                    || !showSeat.getLockedUntil().isAfter(now)) {

                throw new ResourceConflictException(
                        "Seat reservation is no longer valid");
            }
        }

        PaymentStrategy strategy = strategyFactory
                .getStrategy(request.paymentMethod());

        // Local simulation only. No external network call.

        PaymentStrategy.PaymentResult result =
                strategy.processPayment(
                        booking.getTotalAmount(),
                        request.simulatedOutcome());

        PaymentStatus paymentStatus = result.successful()
                ? PaymentStatus.SUCCESS
                : PaymentStatus.FAILED;

        Payment payment = new Payment(
                booking,
                request.paymentMethod(),
                booking.getTotalAmount(),
                normalizedKey,
                result.transactionId(),
                paymentStatus,
                result.failureReason());

        paymentRepository.saveAndFlush(payment);

        if (result.successful()) {

            for (ShowSeat showSeat : showSeats) {

                showSeat.setStatus(ShowSeatStatus.BOOKED);
                showSeat.setLockedUntil(null);
                showSeat.setLockedByBooking(null);
            }

            showSeatRepository.saveAllAndFlush(showSeats);

            booking.setStatus(BookingStatus.CONFIRMED);

            bookingRepository.saveAndFlush(booking);
        }

        return paymentMapper.toResponse(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(
            String email,
            Long paymentId) {

        User user = findActiveUser(email);

        Payment payment = paymentRepository
                .findByIdAndBooking_User_Id(
                        paymentId,
                        user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Payment not found"));

        return paymentMapper.toResponse(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getBookingPayments(
            String email,
            Long bookingId) {

        User user = findActiveUser(email);

        bookingRepository.findByIdAndUser_Id(
                bookingId,
                user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"));

        return paymentRepository
                .findByBooking_IdOrderByIdDesc(bookingId)
                .stream()
                .map(paymentMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PaymentResponse> getMyPayments(
            String email,
            int page,
            int size) {

        User user = findActiveUser(email);

        if (page < 0 || size < 1 || size > 100
                || (long) page * size > Integer.MAX_VALUE) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters");
        }

        var pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "id"));

        var payments = paymentRepository
                .findByBooking_User_Id(
                        user.getId(),
                        pageable)
                .map(paymentMapper::toResponse);

        return PageResponse.from(payments);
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

    private String validateIdempotencyKey(String key) {

        if (key == null || key.length() != 36) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Idempotency-Key must be a valid UUID");
        }

        try {

            String normalized = UUID.fromString(key).toString();

            if (!normalized.equalsIgnoreCase(key)) {

                throw new IllegalArgumentException(
                        "Invalid UUID format");
            }

            return normalized;

        } catch (IllegalArgumentException ex) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Idempotency-Key must be a valid UUID");
        }
    }
}