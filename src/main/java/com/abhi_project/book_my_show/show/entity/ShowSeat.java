package com.abhi_project.book_my_show.show.entity;

import java.math.BigDecimal;
import java.time.Instant;

import com.abhi_project.book_my_show.booking.entity.Booking;
import com.abhi_project.book_my_show.common.entity.BaseEntity;
import com.abhi_project.book_my_show.seat.entity.Seat;
import com.abhi_project.book_my_show.seat.enums.SeatType;
import com.abhi_project.book_my_show.show.enums.ShowSeatStatus;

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
    name = "show_seats",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_show_seat",
            columnNames = {"show_id", "seat_id"}
        )
    },
    indexes = {
        @Index(
            name = "idx_show_seat_status",
            columnList = "show_id, status"
        ),
        @Index(
            name = "idx_show_seat_expiry",
            columnList = "status, locked_until"
        )
    }
)
public class ShowSeat extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "show_id", nullable = false)
    private Show show;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    @Enumerated(EnumType.STRING)
    @Column(name = "seat_type", nullable = false)
    private SeatType seatType;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShowSeatStatus status = ShowSeatStatus.AVAILABLE;

    @Column(name = "locked_until")
    private Instant lockedUntil;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "locked_by_booking_id")
    private Booking lockedByBooking;

    @Version
    private Long version;

    protected ShowSeat() {
    }

    public ShowSeat(
            Show show,
            Seat seat,
            SeatType seatType,
            BigDecimal price) {

        this.show = show;
        this.seat = seat;
        this.seatType = seatType;
        this.price = price;
    }

    public Show getShow() {
        return show;
    }

    public Seat getSeat() {
        return seat;
    }

    public SeatType getSeatType() {
        return seatType;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public ShowSeatStatus getStatus() {
        return status;
    }

    public Instant getLockedUntil() {
        return lockedUntil;
    }

    public Booking getLockedByBooking() {
        return lockedByBooking;
    }

    public Long getVersion() {
        return version;
    }

    public void setStatus(ShowSeatStatus status) {
        this.status = status;
    }

    public void setLockedUntil(Instant lockedUntil) {
        this.lockedUntil = lockedUntil;
    }

    public void setLockedByBooking(Booking lockedByBooking) {
        this.lockedByBooking = lockedByBooking;
    }
}