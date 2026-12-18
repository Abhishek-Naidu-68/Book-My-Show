package com.abhi_project.book_my_show.payment.strategy;

import java.math.BigDecimal;

import com.abhi_project.book_my_show.payment.enums.PaymentMethod;
import com.abhi_project.book_my_show.payment.enums.PaymentOutcome;

public interface PaymentStrategy {

    PaymentMethod getPaymentMethod();

    PaymentResult processPayment(
            BigDecimal amount,
            PaymentOutcome outcome);

    record PaymentResult(
            boolean successful,
            String transactionId,
            String failureReason
    ) {
    }
}