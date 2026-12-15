package com.abhi_project.book_my_show.booking.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import com.abhi_project.book_my_show.booking.dto.BookingResponse;
import com.abhi_project.book_my_show.booking.dto.BookingSeatResponse;
import com.abhi_project.book_my_show.booking.entity.Booking;
import com.abhi_project.book_my_show.booking.entity.BookingSeat;
import com.abhi_project.book_my_show.show.entity.Show;
import com.abhi_project.book_my_show.show.entity.ShowSeat;

@Component
public class BookingMapper {

    public BookingResponse toResponse(
            Booking booking,
            List<BookingSeat> bookingSeats) {

        Show show = booking.getShow();

        List<BookingSeatResponse> seats = bookingSeats
                .stream()
                .map(this::toSeatResponse)
                .toList();

        return new BookingResponse(
                booking.getId(),
                booking.getBookingReference(),
                booking.getUser().getId(),
                show.getId(),
                show.getMovie().getTitle(),
                show.getScreen().getTheatre().getName(),
                show.getScreen().getName(),
                show.getStartTime(),
                booking.getStatus(),
                booking.getTotalAmount(),
                seats.size(),
                seats,
                booking.getExpiresAt(),
                booking.getCreatedAt(),
                booking.getUpdatedAt()
        );
    }

    private BookingSeatResponse toSeatResponse(
            BookingSeat bookingSeat) {

        ShowSeat showSeat = bookingSeat.getShowSeat();

        return new BookingSeatResponse(
                showSeat.getId(),
                showSeat.getSeat().getId(),
                showSeat.getSeat().getSeatLabel(),
                showSeat.getSeatType(),
                bookingSeat.getPrice()
        );
    }
}