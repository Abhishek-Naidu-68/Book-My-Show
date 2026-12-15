package com.abhi_project.book_my_show.booking.entity;

import java.math.BigDecimal;

import com.abhi_project.book_my_show.common.entity.BaseEntity;
import com.abhi_project.book_my_show.show.entity.ShowSeat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "booking_seats",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_booking_show_seat",
            columnNames = {
                "booking_id",
                "show_seat_id"
            }
        )
    }
)
public class BookingSeat extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "show_seat_id", nullable = false)
    private ShowSeat showSeat;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    protected BookingSeat() {
    }

    public BookingSeat(
            Booking booking,
            ShowSeat showSeat,
            BigDecimal price) {

        this.booking = booking;
        this.showSeat = showSeat;
        this.price = price;
    }

    public Booking getBooking() {
        return booking;
    }

    public ShowSeat getShowSeat() {
        return showSeat;
    }

    public BigDecimal getPrice() {
        return price;
    }
}