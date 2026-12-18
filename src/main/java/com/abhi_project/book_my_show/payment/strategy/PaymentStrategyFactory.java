package com.abhi_project.book_my_show.payment.strategy;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.abhi_project.book_my_show.payment.enums.PaymentMethod;

@Component
public class PaymentStrategyFactory {

    private final Map<PaymentMethod, PaymentStrategy> strategies =
            new EnumMap<>(PaymentMethod.class);

    public PaymentStrategyFactory(
            List<PaymentStrategy> paymentStrategies) {

        for (PaymentStrategy strategy : paymentStrategies) {

            PaymentStrategy existing = strategies.putIfAbsent(
                    strategy.getPaymentMethod(),
                    strategy);

            if (existing != null) {

                throw new IllegalStateException(
                        "Duplicate payment strategy: "
                        + strategy.getPaymentMethod());
            }
        }

        for (PaymentMethod method : PaymentMethod.values()) {

            if (!strategies.containsKey(method)) {

                throw new IllegalStateException(
                        "Missing payment strategy: " + method);
            }
        }
    }

    public PaymentStrategy getStrategy(
            PaymentMethod paymentMethod) {

        PaymentStrategy strategy =
                strategies.get(paymentMethod);

        if (strategy == null) {

            throw new IllegalArgumentException(
                    "Unsupported payment method");
        }

        return strategy;
    }
}