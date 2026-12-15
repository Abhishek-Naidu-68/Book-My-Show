
package com.abhi_project.book_my_show.show.service;

import java.time.Instant;
import java.util.List;

import com.abhi_project.book_my_show.common.dto.PageResponse;
import com.abhi_project.book_my_show.show.dto.ShowAvailabilityResponse;
import com.abhi_project.book_my_show.show.dto.ShowRequest;
import com.abhi_project.book_my_show.show.dto.ShowResponse;
import com.abhi_project.book_my_show.show.dto.ShowSeatResponse;
import com.abhi_project.book_my_show.show.enums.ShowStatus;

public interface ShowService {

    ShowResponse createShow(ShowRequest request);

    ShowResponse getShowById(Long id);

    PageResponse<ShowResponse> getAllShows(
            int page,
            int size,
            String sortBy,
            String direction
    );

    ShowResponse rescheduleShow(
            Long id,
            Instant startTime
    );

    ShowResponse updateShowStatus(
            Long id,
            ShowStatus status
    );

    void cancelShow(Long id);

    PageResponse<ShowResponse> getShowsByMovie(
            Long movieId,
            int page,
            int size
    );

    PageResponse<ShowResponse> getShowsByScreen(
            Long screenId,
            int page,
            int size
    );

    PageResponse<ShowResponse> getBookableShows(
            int page,
            int size
    );

    PageResponse<ShowResponse> searchShows(
            Long movieId,
            Long cityId,
            Long theatreId,
            Long screenId,
            ShowStatus status,
            Instant fromTime,
            Instant toTime,
            int page,
            int size
    );

    List<ShowSeatResponse> getShowSeats(
            Long showId,
            boolean availableOnly
    );

    ShowAvailabilityResponse getShowAvailability(
            Long showId
    );

    ShowSeatResponse updateShowSeatStatus(
            Long showId,
            Long showSeatId,
            boolean blocked
    );
}
