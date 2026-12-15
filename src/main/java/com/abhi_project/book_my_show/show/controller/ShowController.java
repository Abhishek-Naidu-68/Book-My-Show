
package com.abhi_project.book_my_show.show.controller;

import java.time.Instant;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.abhi_project.book_my_show.common.dto.PageResponse;
import com.abhi_project.book_my_show.show.dto.ShowAvailabilityResponse;
import com.abhi_project.book_my_show.show.dto.ShowRequest;
import com.abhi_project.book_my_show.show.dto.ShowResponse;
import com.abhi_project.book_my_show.show.dto.ShowSeatResponse;
import com.abhi_project.book_my_show.show.enums.ShowStatus;
import com.abhi_project.book_my_show.show.service.ShowService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/shows")
public class ShowController {

    private final ShowService showService;

    public ShowController(ShowService showService) {

        this.showService = showService;
    }

    // 1. Create show

    @PostMapping
    public ResponseEntity<ShowResponse> createShow(
            @Valid @RequestBody ShowRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(showService.createShow(request));
    }

    // 2. Get show by ID

    @GetMapping("/{id}")
    public ResponseEntity<ShowResponse> getShowById(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(
                showService.getShowById(id)
        );
    }

    // 3. Get all shows

    @GetMapping
    public ResponseEntity<PageResponse<ShowResponse>> getAllShows(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "startTime") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                showService.getAllShows(
                        page, size, sortBy, direction
                )
        );
    }

    // 4. Reschedule show

    @PatchMapping("/{id}/schedule")
    public ResponseEntity<ShowResponse> rescheduleShow(
            @PathVariable @Positive Long id,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant startTime) {

        return ResponseEntity.ok(
                showService.rescheduleShow(id, startTime)
        );
    }

    // 5. Update show status

    @PatchMapping("/{id}/status")
    public ResponseEntity<ShowResponse> updateShowStatus(
            @PathVariable @Positive Long id,
            @RequestParam ShowStatus status) {

        return ResponseEntity.ok(
                showService.updateShowStatus(id, status)
        );
    }

    // 6. Cancel show

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelShow(
            @PathVariable @Positive Long id) {

        showService.cancelShow(id);

        return ResponseEntity.noContent().build();
    }

    // 7. Get shows by movie

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<PageResponse<ShowResponse>> getShowsByMovie(
            @PathVariable @Positive Long movieId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                showService.getShowsByMovie(
                        movieId, page, size
                )
        );
    }

    // 8. Get shows by screen

    @GetMapping("/screen/{screenId}")
    public ResponseEntity<PageResponse<ShowResponse>> getShowsByScreen(
            @PathVariable @Positive Long screenId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                showService.getShowsByScreen(
                        screenId, page, size
                )
        );
    }

    // 9. Get bookable shows

    @GetMapping("/bookable")
    public ResponseEntity<PageResponse<ShowResponse>> getBookableShows(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                showService.getBookableShows(page, size)
        );
    }

    // 10. Search shows

    @GetMapping("/search")
    public ResponseEntity<PageResponse<ShowResponse>> searchShows(
            @RequestParam(required = false)
            @Positive Long movieId,

            @RequestParam(required = false)
            @Positive Long cityId,

            @RequestParam(required = false)
            @Positive Long theatreId,

            @RequestParam(required = false)
            @Positive Long screenId,

            @RequestParam(required = false)
            ShowStatus status,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant fromTime,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            Instant toTime,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size) {

        return ResponseEntity.ok(
                showService.searchShows(
                        movieId,
                        cityId,
                        theatreId,
                        screenId,
                        status,
                        fromTime,
                        toTime,
                        page,
                        size
                )
        );
    }

    // 11. Get show seats

    @GetMapping("/{showId}/seats")
    public ResponseEntity<List<ShowSeatResponse>> getShowSeats(
            @PathVariable @Positive Long showId,
            @RequestParam(defaultValue = "false")
            boolean availableOnly) {

        return ResponseEntity.ok(
                showService.getShowSeats(
                        showId, availableOnly
                )
        );
    }

    // 12. Get show availability

    @GetMapping("/{showId}/availability")
    public ResponseEntity<ShowAvailabilityResponse> getShowAvailability(
            @PathVariable @Positive Long showId) {

        return ResponseEntity.ok(
                showService.getShowAvailability(showId)
        );
    }

    // 13. Block or unblock show seat

    @PatchMapping("/{showId}/seats/{showSeatId}/status")
    public ResponseEntity<ShowSeatResponse> updateShowSeatStatus(
            @PathVariable @Positive Long showId,
            @PathVariable @Positive Long showSeatId,
            @RequestParam boolean blocked) {

        return ResponseEntity.ok(
                showService.updateShowSeatStatus(
                        showId,
                        showSeatId,
                        blocked
                )
        );
    }
}
