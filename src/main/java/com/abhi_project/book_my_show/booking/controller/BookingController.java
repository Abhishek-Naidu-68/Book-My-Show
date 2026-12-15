package com.abhi_project.book_my_show.booking.controller;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.abhi_project.book_my_show.booking.dto.BookingRequest;
import com.abhi_project.book_my_show.booking.dto.BookingResponse;
import com.abhi_project.book_my_show.booking.service.BookingService;
import com.abhi_project.book_my_show.common.dto.PageResponse;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(
            BookingService bookingService) {

        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
            Principal principal,
            @Valid @RequestBody BookingRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(bookingService.createBooking(
                        principal.getName(),
                        request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> getBookingById(
            Principal principal,
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(
                bookingService.getBookingById(
                        principal.getName(),
                        id));
    }

    @GetMapping("/me")
    public ResponseEntity<PageResponse<BookingResponse>>
            getMyBookings(
                    Principal principal,
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                bookingService.getMyBookings(
                        principal.getName(),
                        page,
                        size));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(
            Principal principal,
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(
                bookingService.cancelBooking(
                        principal.getName(),
                        id));
    }
}