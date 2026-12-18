package com.abhi_project.book_my_show.payment.strategy;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.abhi_project.book_my_show.payment.enums.PaymentMethod;
import com.abhi_project.book_my_show.payment.enums.PaymentOutcome;

@Component
public class UpiPaymentStrategy
        implements PaymentStrategy {

    @Override
    public PaymentMethod getPaymentMethod() {
        return PaymentMethod.UPI;
    }

    @Override
    public PaymentResult processPayment(
            BigDecimal amount,
            PaymentOutcome outcome) {

        String transactionId =
                "UPI-" + UUID.randomUUID();

        if (outcome == PaymentOutcome.FAILURE) {

            return new PaymentResult(
                    false,
                    transactionId,
                    "Simulated UPI payment failure");
        }

        return new PaymentResult(
                true,
                transactionId,
                null);
    }
}