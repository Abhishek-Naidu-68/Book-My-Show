
package com.abhi_project.book_my_show.show.mapper;

import java.time.Instant;

import org.springframework.stereotype.Component;

import com.abhi_project.book_my_show.city.entity.City;
import com.abhi_project.book_my_show.movie.entity.Movie;
import com.abhi_project.book_my_show.screen.entity.Screen;
import com.abhi_project.book_my_show.seat.entity.Seat;
import com.abhi_project.book_my_show.show.dto.ShowRequest;
import com.abhi_project.book_my_show.show.dto.ShowResponse;
import com.abhi_project.book_my_show.show.dto.ShowSeatResponse;
import com.abhi_project.book_my_show.show.entity.Show;
import com.abhi_project.book_my_show.show.entity.ShowSeat;
import com.abhi_project.book_my_show.show.enums.ShowSeatStatus;
import com.abhi_project.book_my_show.show.enums.ShowStatus;
import com.abhi_project.book_my_show.theater.entity.Theatre;

@Component
public class ShowMapper {

    public Show toEntity(
            ShowRequest request,
            Movie movie,
            Screen screen,
            Instant endTime) {

        return new Show(
                movie,
                screen,
                request.startTime(),
                endTime,
                request.silverPrice(),
                request.goldPrice(),
                request.platinumPrice()
        );
    }

    public ShowResponse toResponse(Show show) {

        Movie movie = show.getMovie();
        Screen screen = show.getScreen();
        Theatre theatre = screen.getTheatre();
        City city = theatre.getCity();

        return new ShowResponse(
                show.getId(),
                movie.getId(),
                movie.getTitle(),
                screen.getId(),
                screen.getName(),
                theatre.getId(),
                theatre.getName(),
                city.getId(),
                city.getName(),
                show.getStartTime(),
                show.getEndTime(),
                show.getStatus(),
                show.getSilverPrice(),
                show.getGoldPrice(),
                show.getPlatinumPrice(),
                isBookingAvailable(show, Instant.now()),
                show.getCreatedAt(),
                show.getUpdatedAt()
        );
    }

    public ShowSeatResponse toSeatResponse(
            ShowSeat showSeat,
            boolean showBookingAvailable) {

        Seat seat = showSeat.getSeat();

        boolean bookingAvailable =
                showBookingAvailable
                && seat.isActive()
                && showSeat.getStatus() == ShowSeatStatus.AVAILABLE;

        return new ShowSeatResponse(
                showSeat.getId(),
                showSeat.getShow().getId(),
                seat.getId(),
                seat.getRowLabel(),
                seat.getSeatNumber(),
                seat.getSeatLabel(),
                showSeat.getSeatType(),
                showSeat.getPrice(),
                showSeat.getStatus(),
                showSeat.getLockedUntil(),
                bookingAvailable
        );
    }

    public boolean isBookingAvailable(
            Show show,
            Instant now) {

        Screen screen = show.getScreen();
        Theatre theatre = screen.getTheatre();

        return show.getStatus() == ShowStatus.BOOKING_OPEN
                && show.getStartTime().isAfter(now)
                && show.getMovie().isActive()
                && screen.isActive()
                && theatre.isActive()
                && theatre.getCity().isActive();
    }
}
