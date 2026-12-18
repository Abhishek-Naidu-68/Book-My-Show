package com.abhi_project.book_my_show.payment.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.abhi_project.book_my_show.common.dto.PageResponse;
import com.abhi_project.book_my_show.payment.dto.PaymentRequest;
import com.abhi_project.book_my_show.payment.dto.PaymentResponse;
import com.abhi_project.book_my_show.payment.service.PaymentService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(
            PaymentService paymentService) {

        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> processPayment(
            Principal principal,
            @RequestHeader("Idempotency-Key")
            String idempotencyKey,
            @Valid @RequestBody PaymentRequest request) {

        return ResponseEntity.ok(
                paymentService.processPayment(
                        principal.getName(),
                        idempotencyKey,
                        request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPaymentById(
            Principal principal,
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(
                paymentService.getPaymentById(
                        principal.getName(),
                        id));
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<List<PaymentResponse>>
            getBookingPayments(
                    Principal principal,
                    @PathVariable @Positive Long bookingId) {

        return ResponseEntity.ok(
                paymentService.getBookingPayments(
                        principal.getName(),
                        bookingId));
    }

    @GetMapping("/me")
    public ResponseEntity<PageResponse<PaymentResponse>>
            getMyPayments(
                    Principal principal,
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                paymentService.getMyPayments(
                        principal.getName(),
                        page,
                        size));
    }
}