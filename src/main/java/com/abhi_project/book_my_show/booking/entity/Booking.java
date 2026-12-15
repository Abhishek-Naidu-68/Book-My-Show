package com.abhi_project.book_my_show.booking.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.abhi_project.book_my_show.booking.enums.BookingStatus;
import com.abhi_project.book_my_show.common.entity.BaseEntity;
import com.abhi_project.book_my_show.show.entity.Show;
import com.abhi_project.book_my_show.user.entity.User;

import jakarta.persistence.*;

@Entity
@Table(
    name = "bookings",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_booking_reference",
            columnNames = "booking_reference"
        )
    },
    indexes = {
        @Index(
            name = "idx_booking_user",
            columnList = "user_id"
        ),
        @Index(
            name = "idx_booking_expiry",
            columnList = "status, expires_at"
        )
    }
)
public class Booking extends BaseEntity {

    @Column(
        name = "booking_reference",
        nullable = false,
        updatable = false,
        length = 36
    )
    private String bookingReference;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "show_id", nullable = false)
    private Show show;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private BookingStatus status;

    @Column(
        name = "total_amount",
        nullable = false,
        precision = 12,
        scale = 2
    )
    private BigDecimal totalAmount;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Version
    private Long version;

    protected Booking() {
    }

    public Booking(
            User user,
            Show show,
            BigDecimal totalAmount,
            Instant expiresAt) {

        this.bookingReference = UUID.randomUUID().toString();
        this.user = user;
        this.show = show;
        this.totalAmount = totalAmount;
        this.expiresAt = expiresAt;
        this.status = BookingStatus.PENDING_PAYMENT;
    }

    public String getBookingReference() {
        return bookingReference;
    }

    public User getUser() {
        return user;
    }

    public Show getShow() {
        return show;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Long getVersion() {
        return version;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }
}