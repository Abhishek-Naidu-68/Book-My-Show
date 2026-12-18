package com.abhi_project.book_my_show.cancellation.controller;

import java.security.Principal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.abhi_project.book_my_show.cancellation.dto.CancellationResponse;
import com.abhi_project.book_my_show.cancellation.service.CancellationService;

import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/cancellations")
public class CancellationController {

    private final CancellationService cancellationService;

    public CancellationController(
            CancellationService cancellationService) {

        this.cancellationService = cancellationService;
    }

    @PostMapping("/booking/{bookingId}")
    public ResponseEntity<CancellationResponse>
            cancelConfirmedBooking(
                    Principal principal,
                    @PathVariable @Positive Long bookingId) {

        return ResponseEntity.ok(
                cancellationService.cancelConfirmedBooking(
                        principal.getName(),
                        bookingId));
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<CancellationResponse>
            getCancellationDetails(
                    Principal principal,
                    @PathVariable @Positive Long bookingId) {

        return ResponseEntity.ok(
                cancellationService.getCancellationDetails(
                        principal.getName(),
                        bookingId));
    }
}