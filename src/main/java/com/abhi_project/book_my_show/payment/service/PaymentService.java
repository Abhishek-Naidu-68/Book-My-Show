package com.abhi_project.book_my_show.payment.service;

import java.util.List;

import com.abhi_project.book_my_show.common.dto.PageResponse;
import com.abhi_project.book_my_show.payment.dto.PaymentRequest;
import com.abhi_project.book_my_show.payment.dto.PaymentResponse;

public interface PaymentService {

    PaymentResponse processPayment(
            String email,
            String idempotencyKey,
            PaymentRequest request);

    PaymentResponse getPaymentById(
            String email,
            Long paymentId);

    List<PaymentResponse> getBookingPayments(
            String email,
            Long bookingId);

    PageResponse<PaymentResponse> getMyPayments(
            String email,
            int page,
            int size);
}