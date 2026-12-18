package com.abhi_project.book_my_show.payment.mapper;

import org.springframework.stereotype.Component;

import com.abhi_project.book_my_show.payment.dto.PaymentResponse;
import com.abhi_project.book_my_show.payment.entity.Payment;

@Component
public class PaymentMapper {

    public PaymentResponse toResponse(Payment payment) {

        return new PaymentResponse(
                payment.getId(),
                payment.getPaymentReference(),
                payment.getBooking().getId(),
                payment.getBooking().getBookingReference(),
                payment.getPaymentMethod(),
                payment.getStatus(),
                payment.getBooking().getStatus(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getTransactionId(),
                payment.getFailureReason(),
                payment.getPaidAt(),
                payment.getRefundedAt(),
                payment.getCreatedAt(),
                payment.getUpdatedAt()
        );
    }
}