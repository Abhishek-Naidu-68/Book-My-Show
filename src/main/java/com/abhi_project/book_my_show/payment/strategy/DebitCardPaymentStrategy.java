package com.abhi_project.book_my_show.payment.strategy;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.abhi_project.book_my_show.payment.enums.PaymentMethod;
import com.abhi_project.book_my_show.payment.enums.PaymentOutcome;

@Component
public class DebitCardPaymentStrategy
        implements PaymentStrategy {

    @Override
    public PaymentMethod getPaymentMethod() {
        return PaymentMethod.DEBIT_CARD;
    }

    @Override
    public PaymentResult processPayment(
            BigDecimal amount,
            PaymentOutcome outcome) {

        String transactionId =
                "DC-" + UUID.randomUUID();

        if (outcome == PaymentOutcome.FAILURE) {

            return new PaymentResult(
                    false,
                    transactionId,
                    "Simulated debit card payment failure");
        }

        return new PaymentResult(
                true,
                transactionId,
                null);
    }
}