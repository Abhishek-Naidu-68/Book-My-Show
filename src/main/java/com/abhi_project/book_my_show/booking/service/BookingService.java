package com.abhi_project.book_my_show.booking.service;

import com.abhi_project.book_my_show.booking.dto.BookingRequest;
import com.abhi_project.book_my_show.booking.dto.BookingResponse;
import com.abhi_project.book_my_show.common.dto.PageResponse;

public interface BookingService {

    BookingResponse createBooking(
            String email,
            BookingRequest request);

    BookingResponse getBookingById(
            String email,
            Long bookingId);

    PageResponse<BookingResponse> getMyBookings(
            String email,
            int page,
            int size);

    BookingResponse cancelBooking(
            String email,
            Long bookingId);
}