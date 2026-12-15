package com.abhi_project.book_my_show.booking.dto;

import java.math.BigDecimal;

import com.abhi_project.book_my_show.seat.enums.SeatType;

public record BookingSeatResponse(

    Long showSeatId,
    Long seatId,
    String seatLabel,
    SeatType seatType,
    BigDecimal price

) {
}