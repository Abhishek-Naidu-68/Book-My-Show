package com.abhi_project.book_my_show.booking.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.abhi_project.book_my_show.booking.dto.BookingRequest;
import com.abhi_project.book_my_show.booking.dto.BookingResponse;
import com.abhi_project.book_my_show.booking.entity.Booking;
import com.abhi_project.book_my_show.booking.entity.BookingSeat;
import com.abhi_project.book_my_show.booking.enums.BookingStatus;
import com.abhi_project.book_my_show.booking.mapper.BookingMapper;
import com.abhi_project.book_my_show.booking.repository.BookingRepository;
import com.abhi_project.book_my_show.booking.repository.BookingSeatRepository;
import com.abhi_project.book_my_show.common.dto.PageResponse;
import com.abhi_project.book_my_show.common.exception.ResourceConflictException;
import com.abhi_project.book_my_show.common.exception.ResourceNotFoundException;
import com.abhi_project.book_my_show.show.entity.Show;
import com.abhi_project.book_my_show.show.entity.ShowSeat;
import com.abhi_project.book_my_show.show.enums.ShowSeatStatus;
import com.abhi_project.book_my_show.show.mapper.ShowMapper;
import com.abhi_project.book_my_show.show.repository.ShowRepository;
import com.abhi_project.book_my_show.show.repository.ShowSeatRepository;
import com.abhi_project.book_my_show.user.entity.User;
import com.abhi_project.book_my_show.user.repository.UserRepository;

@Service
public class BookingServiceImplementation
        implements BookingService {

    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final UserRepository userRepository;
    private final BookingMapper bookingMapper;
    private final ShowMapper showMapper;
    private final BookingExpiryService bookingExpiryService;
    private final long holdSeconds;

    public BookingServiceImplementation(
            BookingRepository bookingRepository,
            BookingSeatRepository bookingSeatRepository,
            ShowRepository showRepository,
            ShowSeatRepository showSeatRepository,
            UserRepository userRepository,
            BookingMapper bookingMapper,
            ShowMapper showMapper,
            BookingExpiryService bookingExpiryService,
            @Value("${app.booking.hold-seconds:300}")
            long holdSeconds) {

        if (holdSeconds <= 0) {
            throw new IllegalArgumentException(
                    "Booking hold duration must be positive");
        }

        this.bookingRepository = bookingRepository;
        this.bookingSeatRepository = bookingSeatRepository;
        this.showRepository = showRepository;
        this.showSeatRepository = showSeatRepository;
        this.userRepository = userRepository;
        this.bookingMapper = bookingMapper;
        this.showMapper = showMapper;
        this.bookingExpiryService = bookingExpiryService;
        this.holdSeconds = holdSeconds;
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BookingResponse createBooking(
            String email,
            BookingRequest request) {

        User user = findActiveUser(email);

        List<Long> seatIds = request.showSeatIds();

        if (seatIds == null
                || seatIds.isEmpty()
                || seatIds.size() > 6
                || seatIds.stream().anyMatch(
                        id -> id == null || id <= 0)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Select between 1 and 6 valid seats");
        }

        if (new HashSet<>(seatIds).size() != seatIds.size()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Duplicate seat IDs are not allowed");
        }

        Show show = showRepository
                .findByIdForUpdate(request.showId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Show not found"));

        if (!showMapper.isBookingAvailable(
                show, Instant.now())) {

            throw new ResourceConflictException(
                    "Booking is not available for this show");
        }

        List<ShowSeat> showSeats = showSeatRepository
                .findAllByIdsForUpdate(
                        show.getId(),
                        seatIds.stream().sorted().toList());

        if (showSeats.size() != seatIds.size()) {

            throw new ResourceNotFoundException(
                    "One or more seats do not belong to this show");
        }

        for (ShowSeat showSeat : showSeats) {

            if (showSeat.getStatus()
                    != ShowSeatStatus.AVAILABLE
                    || !showSeat.getSeat().isActive()
                    || showSeat.getLockedByBooking() != null) {

                throw new ResourceConflictException(
                        "Seat is unavailable: "
                        + showSeat.getSeat().getSeatLabel());
            }
        }

        Instant now = Instant.now();

        if (!showMapper.isBookingAvailable(show, now)) {

            throw new ResourceConflictException(
                    "Booking is no longer available");
        }

        Instant expiresAt = now.plusSeconds(holdSeconds);

        if (expiresAt.isAfter(show.getStartTime())) {
            expiresAt = show.getStartTime();
        }

        BigDecimal totalAmount = showSeats.stream()
                .map(ShowSeat::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Booking booking = bookingRepository.saveAndFlush(
                new Booking(
                        user,
                        show,
                        totalAmount,
                        expiresAt));

        List<BookingSeat> bookingSeats = showSeats.stream()
                .map(showSeat -> new BookingSeat(
                        booking,
                        showSeat,
                        showSeat.getPrice()))
                .toList();

        bookingSeatRepository.saveAll(bookingSeats);

        for (ShowSeat showSeat : showSeats) {

            showSeat.setStatus(ShowSeatStatus.LOCKED);
            showSeat.setLockedUntil(expiresAt);
            showSeat.setLockedByBooking(booking);
        }

        showSeatRepository.saveAllAndFlush(showSeats);

        return bookingMapper.toResponse(
                booking,
                bookingSeats);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponse getBookingById(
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

        return toResponse(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BookingResponse> getMyBookings(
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
                Sort.by(
                        Sort.Direction.DESC,
                        "id"));

        var bookings = bookingRepository
                .findByUser_Id(user.getId(), pageable)
                .map(this::toResponse);

        return PageResponse.from(bookings);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BookingResponse cancelBooking(
            String email,
            Long bookingId) {

        User user = findActiveUser(email);

        Long showId = bookingRepository
                .findShowIdByBookingId(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"));

        showRepository.findByIdForUpdate(showId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Show not found"));

        Booking booking = bookingRepository
                .findByIdForUpdate(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"));

        if (!booking.getUser().getId()
                .equals(user.getId())) {

            throw new ResourceNotFoundException(
                    "Booking not found");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED
                || booking.getStatus() == BookingStatus.EXPIRED) {

            return toResponse(booking);
        }

        if (booking.getStatus()
                != BookingStatus.PENDING_PAYMENT) {

            throw new ResourceConflictException(
                    "Only pending bookings can be cancelled");
        }

        BookingStatus targetStatus =
                booking.getExpiresAt().isAfter(Instant.now())
                ? BookingStatus.CANCELLED
                : BookingStatus.EXPIRED;

        bookingExpiryService.releaseHeldSeats(booking);

        booking.setStatus(targetStatus);

        bookingRepository.saveAndFlush(booking);

        return toResponse(booking);
    }

    private BookingResponse toResponse(Booking booking) {

        List<BookingSeat> bookingSeats =
                bookingSeatRepository
                        .findByBooking_IdOrderByIdAsc(
                                booking.getId());

        return bookingMapper.toResponse(
                booking,
                bookingSeats);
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
}