package com.abhi_project.book_my_show.ticket.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.abhi_project.book_my_show.booking.entity.Booking;
import com.abhi_project.book_my_show.booking.entity.BookingSeat;
import com.abhi_project.book_my_show.booking.enums.BookingStatus;
import com.abhi_project.book_my_show.booking.repository.BookingRepository;
import com.abhi_project.book_my_show.booking.repository.BookingSeatRepository;
import com.abhi_project.book_my_show.common.exception.ResourceConflictException;
import com.abhi_project.book_my_show.common.exception.ResourceNotFoundException;
import com.abhi_project.book_my_show.payment.entity.Payment;
import com.abhi_project.book_my_show.payment.enums.PaymentStatus;
import com.abhi_project.book_my_show.payment.repository.PaymentRepository;
import com.abhi_project.book_my_show.show.entity.Show;
import com.abhi_project.book_my_show.show.enums.ShowSeatStatus;
import com.abhi_project.book_my_show.show.enums.ShowStatus;
import com.abhi_project.book_my_show.ticket.dto.TicketResponse;
import com.abhi_project.book_my_show.ticket.dto.TicketVerificationResponse;
import com.abhi_project.book_my_show.user.entity.User;
import com.abhi_project.book_my_show.user.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class TicketServiceImplementation
        implements TicketService {

    private final BookingRepository bookingRepository;

    private final BookingSeatRepository bookingSeatRepository;

    private final PaymentRepository paymentRepository;

    private final UserRepository userRepository;

    public TicketServiceImplementation(
            BookingRepository bookingRepository,
            BookingSeatRepository bookingSeatRepository,
            PaymentRepository paymentRepository,
            UserRepository userRepository) {

        this.bookingRepository = bookingRepository;
        this.bookingSeatRepository = bookingSeatRepository;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public TicketResponse getTicket(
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
                != BookingStatus.CONFIRMED) {

            throw new ResourceConflictException(
                    "Tickets are available only "
                    + "for confirmed bookings");
        }

        Show show = booking.getShow();

        if (show.getStatus() == ShowStatus.CANCELLED) {

            throw new ResourceConflictException(
                    "The show has been cancelled");
        }

        Payment payment = findSuccessfulPayment(booking)
                .orElseThrow(() ->
                        new ResourceConflictException(
                                "Valid successful payment not found"));

        List<BookingSeat> bookingSeats =
                bookingSeatRepository
                    .findByBooking_IdOrderByIdAsc(
                            booking.getId());

        if (!areSeatsValid(booking, bookingSeats)) {

            throw new ResourceConflictException(
                    "Booking seat information is invalid");
        }

        List<String> seatLabels =
                extractSeatLabels(bookingSeats);

        return new TicketResponse(
                booking.getId(),
                booking.getBookingReference(),
                show.getMovie().getTitle(),
                show.getScreen().getTheatre().getName(),
                show.getScreen().getName(),
                show.getScreen().getTheatre()
                        .getCity().getName(),
                show.getStartTime(),
                show.getEndTime(),
                seatLabels,
                seatLabels.size(),
                booking.getTotalAmount(),
                payment.getCurrency(),
                payment.getPaymentReference(),
                payment.getPaidAt()
        );
    }

    @Override
    public TicketVerificationResponse verifyTicket(
            String bookingReference) {

        Booking booking = bookingRepository
                .findByBookingReference(
                        bookingReference.strip())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Ticket not found"));

        if (booking.getStatus()
                != BookingStatus.CONFIRMED) {

            return buildVerificationResponse(
                    booking,
                    false,
                    List.of(),
                    "Booking is not confirmed");
        }

        Show show = booking.getShow();

        if (show.getStatus() == ShowStatus.CANCELLED) {

            return buildVerificationResponse(
                    booking,
                    false,
                    List.of(),
                    "The show has been cancelled");
        }

        if (show.getStatus() == ShowStatus.COMPLETED
                || !show.getEndTime().isAfter(Instant.now())) {

            return buildVerificationResponse(
                    booking,
                    false,
                    List.of(),
                    "The show has already ended");
        }

        if (findSuccessfulPayment(booking).isEmpty()) {

            return buildVerificationResponse(
                    booking,
                    false,
                    List.of(),
                    "Valid successful payment not found");
        }

        List<BookingSeat> bookingSeats =
                bookingSeatRepository
                    .findByBooking_IdOrderByIdAsc(
                            booking.getId());

        if (!areSeatsValid(booking, bookingSeats)) {

            return buildVerificationResponse(
                    booking,
                    false,
                    List.of(),
                    "Booking seat information is invalid");
        }

        return buildVerificationResponse(
                booking,
                true,
                extractSeatLabels(bookingSeats),
                "Ticket is valid");
    }

    private Optional<Payment> findSuccessfulPayment(
            Booking booking) {

        List<Payment> payments =
                paymentRepository
                    .findByBooking_IdOrderByIdDesc(
                            booking.getId());

        boolean refunded = payments.stream()
                .anyMatch(payment ->
                    payment.getStatus()
                            == PaymentStatus.REFUNDED);

        if (refunded) {
            return Optional.empty();
        }

        List<Payment> successfulPayments =
                payments.stream()
                    .filter(payment ->
                        payment.getStatus()
                                == PaymentStatus.SUCCESS)
                    .toList();

        if (successfulPayments.size() != 1) {
            return Optional.empty();
        }

        Payment payment = successfulPayments.getFirst();

        if (payment.getAmount().compareTo(
                    booking.getTotalAmount()) != 0
                || payment.getPaidAt() == null) {

            return Optional.empty();
        }

        return Optional.of(payment);
    }

    private boolean areSeatsValid(
            Booking booking,
            List<BookingSeat> bookingSeats) {

        if (bookingSeats.isEmpty()) {
            return false;
        }

        long uniqueSeatCount =
                bookingSeats.stream()
                    .map(bookingSeat ->
                        bookingSeat.getShowSeat().getId())
                    .distinct()
                    .count();

        if (uniqueSeatCount != bookingSeats.size()) {
            return false;
        }

        return bookingSeats.stream()
                .allMatch(bookingSeat ->

                    bookingSeat.getShowSeat()
                        .getShow().getId()
                        .equals(booking.getShow().getId())

                    && bookingSeat.getShowSeat()
                        .getStatus() == ShowSeatStatus.BOOKED
                );
    }

    private List<String> extractSeatLabels(
            List<BookingSeat> bookingSeats) {

        return bookingSeats.stream()
                .map(bookingSeat ->
                    bookingSeat.getShowSeat()
                        .getSeat()
                        .getSeatLabel())
                .toList();
    }

    private TicketVerificationResponse
            buildVerificationResponse(
                    Booking booking,
                    boolean valid,
                    List<String> seats,
                    String message) {

        Show show = booking.getShow();

        return new TicketVerificationResponse(
                booking.getBookingReference(),
                valid,
                booking.getStatus(),
                show.getId(),
                show.getStartTime(),
                show.getEndTime(),
                seats,
                message
        );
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