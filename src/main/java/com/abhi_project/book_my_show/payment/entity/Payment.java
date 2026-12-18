package com.abhi_project.book_my_show.payment.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.abhi_project.book_my_show.booking.entity.Booking;
import com.abhi_project.book_my_show.common.entity.BaseEntity;
import com.abhi_project.book_my_show.payment.enums.PaymentMethod;
import com.abhi_project.book_my_show.payment.enums.PaymentStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;

@Entity
@Table(
    name = "payments",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_payment_reference",
            columnNames = "payment_reference"
        ),
        @UniqueConstraint(
            name = "uk_payment_transaction",
            columnNames = "transaction_id"
        ),
        @UniqueConstraint(
            name = "uk_payment_idempotency",
            columnNames = {
                "booking_id",
                "idempotency_key"
            }
        )
    },
    indexes = {
        @Index(
            name = "idx_payment_booking_status",
            columnList = "booking_id, status"
        )
    }
)
public class Payment extends BaseEntity {

    @Column(
        name = "payment_reference",
        nullable = false,
        updatable = false,
        length = 36
    )
    private String paymentReference;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "transaction_id", nullable = false, length = 100)
    private String transactionId;

    @Column(
        name = "idempotency_key",
        nullable = false,
        updatable = false,
        length = 36
    )
    private String idempotencyKey;

    @Column(name = "failure_reason", length = 255)
    private String failureReason;

    @Column(name = "paid_at")
    private Instant paidAt;

    @Column(name = "refunded_at")
    private Instant refundedAt;

    @Version
    private Long version;

    protected Payment() {
    }

    public Payment(
            Booking booking,
            PaymentMethod paymentMethod,
            BigDecimal amount,
            String idempotencyKey,
            String transactionId,
            PaymentStatus status,
            String failureReason) {

        this.paymentReference = UUID.randomUUID().toString();
        this.booking = booking;
        this.paymentMethod = paymentMethod;
        this.amount = amount;
        this.currency = "INR";
        this.idempotencyKey = idempotencyKey;
        this.transactionId = transactionId;
        this.status = status;
        this.failureReason = failureReason;

        if (status == PaymentStatus.SUCCESS) {
            this.paidAt = Instant.now();
        }
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public Booking getBooking() {
        return booking;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public Instant getPaidAt() {
        return paidAt;
    }

    public Instant getRefundedAt() {
        return refundedAt;
    }

    public Long getVersion() {
        return version;
    }

    public void markRefunded() {

        if (status != PaymentStatus.SUCCESS) {
            throw new IllegalStateException(
                    "Only successful payments can be refunded");
        }

        this.status = PaymentStatus.REFUNDED;
        this.refundedAt = Instant.now();
    }
}