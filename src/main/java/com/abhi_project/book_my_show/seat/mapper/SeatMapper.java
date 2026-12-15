
package com.abhi_project.book_my_show.seat.mapper;

import org.springframework.stereotype.Component;

import com.abhi_project.book_my_show.city.entity.City;
import com.abhi_project.book_my_show.screen.entity.Screen;
import com.abhi_project.book_my_show.seat.dto.SeatRequest;
import com.abhi_project.book_my_show.seat.dto.SeatResponse;
import com.abhi_project.book_my_show.seat.dto.SeatUpdateRequest;
import com.abhi_project.book_my_show.seat.entity.Seat;
import com.abhi_project.book_my_show.theater.entity.Theatre;

@Component
public class SeatMapper {

    public Seat toEntity(
            SeatRequest request,
            Screen screen) {

        return new Seat(
                request.rowLabel(),
                request.seatNumber(),
                request.seatType(),
                screen
        );
    }

    public SeatResponse toResponse(Seat seat) {

        Screen screen = seat.getScreen();

        Theatre theatre = screen.getTheatre();

        City city = theatre.getCity();

        boolean available = seat.isActive()
                && screen.isActive()
                && theatre.isActive()
                && city.isActive();

        return new SeatResponse(
                seat.getId(),
                seat.getRowLabel(),
                seat.getSeatNumber(),
                seat.getSeatLabel(),
                seat.getSeatType(),
                screen.getId(),
                screen.getName(),
                theatre.getId(),
                theatre.getName(),
                city.getId(),
                city.getName(),
                seat.isActive(),
                available,
                seat.getCreatedAt(),
                seat.getUpdatedAt()
        );
    }

    public void updateEntity(
            SeatUpdateRequest request,
            Seat seat) {

        seat.setSeatType(request.seatType());
    }
}
