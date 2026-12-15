
package com.abhi_project.book_my_show.show.service.impl;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.abhi_project.book_my_show.common.dto.PageResponse;
import com.abhi_project.book_my_show.common.exception.ResourceConflictException;
import com.abhi_project.book_my_show.common.exception.ResourceNotFoundException;
import com.abhi_project.book_my_show.movie.entity.Movie;
import com.abhi_project.book_my_show.movie.repository.MovieRepository;
import com.abhi_project.book_my_show.screen.entity.Screen;
import com.abhi_project.book_my_show.screen.repository.ScreenRepository;
import com.abhi_project.book_my_show.seat.entity.Seat;
import com.abhi_project.book_my_show.seat.enums.SeatType;
import com.abhi_project.book_my_show.seat.repository.SeatRepository;
import com.abhi_project.book_my_show.show.dto.ShowAvailabilityResponse;
import com.abhi_project.book_my_show.show.dto.ShowRequest;
import com.abhi_project.book_my_show.show.dto.ShowResponse;
import com.abhi_project.book_my_show.show.dto.ShowSeatResponse;
import com.abhi_project.book_my_show.show.entity.Show;
import com.abhi_project.book_my_show.show.entity.ShowSeat;
import com.abhi_project.book_my_show.show.enums.ShowSeatStatus;
import com.abhi_project.book_my_show.show.enums.ShowStatus;
import com.abhi_project.book_my_show.show.mapper.ShowMapper;
import com.abhi_project.book_my_show.show.repository.ShowRepository;
import com.abhi_project.book_my_show.show.repository.ShowSeatRepository;
import com.abhi_project.book_my_show.show.service.ShowService;

@Service
public class ShowServiceImplementation implements ShowService {

    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final MovieRepository movieRepository;
    private final ScreenRepository screenRepository;
    private final SeatRepository seatRepository;
    private final ShowMapper showMapper;

    private final int cleaningBufferMinutes;

    private static final ZoneId CINEMA_ZONE =
            ZoneId.of("Asia/Kolkata");

    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of(
                "id",
                "startTime",
                "endTime",
                "status",
                "createdAt",
                "updatedAt"
            );

    public ShowServiceImplementation(
            ShowRepository showRepository,
            ShowSeatRepository showSeatRepository,
            MovieRepository movieRepository,
            ScreenRepository screenRepository,
            SeatRepository seatRepository,
            ShowMapper showMapper,
            @Value("${app.show.cleaning-buffer-minutes:15}")
            int cleaningBufferMinutes) {

        if (cleaningBufferMinutes < 0) {
            throw new IllegalArgumentException(
                    "Cleaning buffer cannot be negative"
            );
        }

        this.showRepository = showRepository;
        this.showSeatRepository = showSeatRepository;
        this.movieRepository = movieRepository;
        this.screenRepository = screenRepository;
        this.seatRepository = seatRepository;
        this.showMapper = showMapper;
        this.cleaningBufferMinutes = cleaningBufferMinutes;
    }

    // ==================================================
    // 1. CREATE SHOW AND GENERATE SHOW SEATS
    // ==================================================

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ShowResponse createShow(ShowRequest request) {

        Screen screen = findScreenForUpdate(
                request.screenId()
        );

        Movie movie = findMovieById(request.movieId());

        validateMovie(movie);
        validateScreenHierarchy(screen);

        validateStartTime(request.startTime(), movie);

        Instant endTime = request.startTime().plus(
                movie.getDurationMinutes(),
                ChronoUnit.MINUTES
        );

        validateSchedule(
                screen.getId(),
                request.startTime(),
                endTime,
                null
        );

        List<Seat> physicalSeats = seatRepository
                .findByScreen_IdAndActiveTrueOrderByRowLabelAscSeatNumberAsc(
                        screen.getId()
                );

        if (physicalSeats.isEmpty()) {
            throw new ResourceConflictException(
                    "Screen does not contain active seats"
            );
        }

        Show show = showMapper.toEntity(
                request,
                movie,
                screen,
                endTime
        );

        Show savedShow = showRepository.save(show);

        List<ShowSeat> showSeats =
                new ArrayList<>(physicalSeats.size());

        for (Seat seat : physicalSeats) {

            BigDecimal price = resolveSeatPrice(
                    savedShow,
                    seat.getSeatType()
            );

            ShowSeat showSeat = new ShowSeat(
                    savedShow,
                    seat,
                    seat.getSeatType(),
                    price
            );

            showSeats.add(showSeat);
        }

        showSeatRepository.saveAllAndFlush(showSeats);

        return showMapper.toResponse(savedShow);
    }

    // ==================================================
    // 2. GET SHOW BY ID
    // ==================================================

    @Override
    @Transactional(readOnly = true)
    public ShowResponse getShowById(Long id) {

        return showMapper.toResponse(findShowById(id));
    }

    // ==================================================
    // 3. GET ALL SHOWS
    // ==================================================

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ShowResponse> getAllShows(
            int page,
            int size,
            String sortBy,
            String direction) {

        Pageable pageable = buildPageable(
                page, size, sortBy, direction
        );

        return toPageResponse(
                showRepository.findAll(pageable)
        );
    }

    // ==================================================
    // 4. RESCHEDULE SHOW
    // ==================================================

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ShowResponse rescheduleShow(
            Long id,
            Instant startTime) {

        Show existingShow = findShowById(id);

        Screen screen = findScreenForUpdate(
                existingShow.getScreen().getId()
        );

        Show show = findShowForUpdate(id);

        // Refresh after acquiring locks because the entity
        // may already exist in the persistence context.
        refreshShow(show);

        if (show.getStatus() != ShowStatus.SCHEDULED) {
            throw new ResourceConflictException(
                    "Only scheduled shows can be rescheduled"
            );
        }

        if (!show.getStartTime().isAfter(Instant.now())) {
            throw new ResourceConflictException(
                    "A past show cannot be rescheduled"
            );
        }

        validateNoReservations(show.getId());

        validateMovie(show.getMovie());
        validateScreenHierarchy(screen);

        validateStartTime(startTime, show.getMovie());

        Instant endTime = startTime.plus(
                show.getMovie().getDurationMinutes(),
                ChronoUnit.MINUTES
        );

        validateSchedule(
                screen.getId(),
                startTime,
                endTime,
                show.getId()
        );

        show.setStartTime(startTime);
        show.setEndTime(endTime);

        showRepository.flush();

        return showMapper.toResponse(show);
    }

    // ==================================================
    // 5. UPDATE SHOW STATUS
    // ==================================================

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ShowResponse updateShowStatus(
            Long id,
            ShowStatus targetStatus) {

        Show show = findShowForUpdate(id);

        ShowStatus currentStatus = show.getStatus();

        if (currentStatus == targetStatus) {
            return showMapper.toResponse(show);
        }

        validateStatusTransition(
                currentStatus,
                targetStatus
        );

        Instant now = Instant.now();

        switch (targetStatus) {

            case BOOKING_OPEN -> {

                validateMovie(show.getMovie());
                validateScreenHierarchy(show.getScreen());

                if (!show.getStartTime().isAfter(now)) {
                    throw new ResourceConflictException(
                            "Cannot open booking for a past show"
                    );
                }

                boolean hasBookableSeats = showSeatRepository
                        .findByShow_IdOrderBySeat_RowLabelAscSeat_SeatNumberAsc(id)
                        .stream()
                        .anyMatch(seat ->
                                seat.getSeat().isActive()
                                && seat.getStatus()
                                    == ShowSeatStatus.AVAILABLE
                        );

                if (!hasBookableSeats) {
                    throw new ResourceConflictException(
                            "Show does not contain bookable seats"
                    );
                }
            }

            case IN_PROGRESS -> {

                if (now.isBefore(show.getStartTime())) {
                    throw new ResourceConflictException(
                            "Show has not started yet"
                    );
                }

                if (!now.isBefore(show.getEndTime())) {
                    throw new ResourceConflictException(
                            "Show has already reached its end time"
                    );
                }
            }

            case COMPLETED -> {

                if (now.isBefore(show.getEndTime())) {
                    throw new ResourceConflictException(
                            "Show has not ended yet"
                    );
                }
            }

            case CANCELLED -> {

                if (!show.getStartTime().isAfter(now)) {
                    throw new ResourceConflictException(
                            "Started shows cannot be cancelled"
                    );
                }

                validateNoReservations(id);
            }

            default -> {
                // No additional validation required.
            }
        }

        show.setStatus(targetStatus);

        showRepository.flush();

        return showMapper.toResponse(show);
    }

    // ==================================================
    // 6. CANCEL SHOW
    // ==================================================

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void cancelShow(Long id) {

        updateShowStatus(id, ShowStatus.CANCELLED);
    }

    // ==================================================
    // 7. GET SHOWS BY MOVIE
    // ==================================================

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ShowResponse> getShowsByMovie(
            Long movieId,
            int page,
            int size) {

        findMovieById(movieId);

        return toPageResponse(
                showRepository.findByMovie_Id(
                        movieId,
                        defaultPageable(page, size)
                )
        );
    }

    // ==================================================
    // 8. GET SHOWS BY SCREEN
    // ==================================================

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ShowResponse> getShowsByScreen(
            Long screenId,
            int page,
            int size) {

        findScreenById(screenId);

        return toPageResponse(
                showRepository.findByScreen_Id(
                        screenId,
                        defaultPageable(page, size)
                )
        );
    }

    // ==================================================
    // 9. GET BOOKABLE SHOWS
    // ==================================================

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ShowResponse> getBookableShows(
            int page,
            int size) {

        return toPageResponse(
                showRepository.findBookableShows(
                        ShowStatus.BOOKING_OPEN,
                        Instant.now(),
                        defaultPageable(page, size)
                )
        );
    }

    // ==================================================
    // 10. SEARCH SHOWS
    // ==================================================

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ShowResponse> searchShows(
            Long movieId,
            Long cityId,
            Long theatreId,
            Long screenId,
            ShowStatus status,
            Instant fromTime,
            Instant toTime,
            int page,
            int size) {

        Instant from = fromTime == null
                ? Instant.now()
                : fromTime;

        Instant to = toTime == null
                ? from.plus(30, ChronoUnit.DAYS)
                : toTime;

        if (!from.isBefore(to)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "fromTime must be before toTime"
            );
        }

        return toPageResponse(
                showRepository.searchShows(
                        movieId,
                        cityId,
                        theatreId,
                        screenId,
                        status,
                        from,
                        to,
                        defaultPageable(page, size)
                )
        );
    }

    // ==================================================
    // 11. GET SHOW SEATS
    // ==================================================

    @Override
    @Transactional(readOnly = true)
    public List<ShowSeatResponse> getShowSeats(
            Long showId,
            boolean availableOnly) {

        Show show = findShowById(showId);

        boolean bookingAvailable =
                showMapper.isBookingAvailable(
                        show,
                        Instant.now()
                );

        if (availableOnly && !bookingAvailable) {
            return List.of();
        }

        List<ShowSeat> showSeats;

        if (availableOnly) {

            showSeats = showSeatRepository
                    .findByShow_IdAndStatusOrderBySeat_RowLabelAscSeat_SeatNumberAsc(
                            showId,
                            ShowSeatStatus.AVAILABLE
                    );

        } else {

            showSeats = showSeatRepository
                    .findByShow_IdOrderBySeat_RowLabelAscSeat_SeatNumberAsc(
                            showId
                    );
        }

        return showSeats.stream()
                .filter(seat ->
                        !availableOnly || seat.getSeat().isActive()
                )
                .map(seat ->
                        showMapper.toSeatResponse(
                                seat,
                                bookingAvailable
                        )
                )
                .toList();
    }

    // ==================================================
    // 12. GET SHOW AVAILABILITY
    // ==================================================

    @Override
    @Transactional(readOnly = true)
    public ShowAvailabilityResponse getShowAvailability(
            Long showId) {

        Show show = findShowById(showId);

        List<ShowSeat> showSeats = showSeatRepository
                .findByShow_IdOrderBySeat_RowLabelAscSeat_SeatNumberAsc(
                        showId
                );

        long available = 0;
        long locked = 0;
        long booked = 0;
        long blocked = 0;
        long bookable = 0;

        BigDecimal maximumRevenue = BigDecimal.ZERO;
        BigDecimal bookedSeatValue = BigDecimal.ZERO;

        boolean bookingAvailable =
                showMapper.isBookingAvailable(
                        show,
                        Instant.now()
                );

        for (ShowSeat showSeat : showSeats) {

            maximumRevenue = maximumRevenue.add(
                    showSeat.getPrice()
            );

            switch (showSeat.getStatus()) {

                case AVAILABLE -> {

                    available++;

                    if (bookingAvailable
                            && showSeat.getSeat().isActive()) {

                        bookable++;
                    }
                }

                case LOCKED -> locked++;

                case BOOKED -> {

                    booked++;

                    bookedSeatValue = bookedSeatValue.add(
                            showSeat.getPrice()
                    );
                }

                case BLOCKED -> blocked++;
            }
        }

        return new ShowAvailabilityResponse(
                showId,
                show.getStatus(),
                showSeats.size(),
                available,
                locked,
                booked,
                blocked,
                bookable,
                bookingAvailable,
                maximumRevenue,
                bookedSeatValue
        );
    }

    // ==================================================
    // 13. BLOCK OR UNBLOCK SHOW SEAT
    // ==================================================

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ShowSeatResponse updateShowSeatStatus(
            Long showId,
            Long showSeatId,
            boolean blocked) {

        Show show = findShowForUpdate(showId);

        if (show.getStatus() != ShowStatus.SCHEDULED
                && show.getStatus() != ShowStatus.BOOKING_OPEN) {

            throw new ResourceConflictException(
                    "Show seat cannot be modified in current show status"
            );
        }

        if (!show.getStartTime().isAfter(Instant.now())) {
            throw new ResourceConflictException(
                    "Show has already started"
            );
        }

        ShowSeat showSeat = showSeatRepository
                .findByIdForUpdate(showId, showSeatId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Show seat not found with id: "
                                        + showSeatId
                        )
                );

        if (showSeat.getStatus() == ShowSeatStatus.BOOKED
                || showSeat.getStatus() == ShowSeatStatus.LOCKED) {

            throw new ResourceConflictException(
                    "Reserved or booked seats cannot be modified"
            );
        }

        if (!blocked) {

            validateMovie(show.getMovie());
            validateScreenHierarchy(show.getScreen());

            if (!showSeat.getSeat().isActive()) {
                throw new ResourceConflictException(
                        "Physical seat is inactive"
                );
            }
        }

        showSeat.setStatus(
                blocked
                        ? ShowSeatStatus.BLOCKED
                        : ShowSeatStatus.AVAILABLE
        );

        showSeat.setLockedUntil(null);

        showSeatRepository.flush();

        return showMapper.toSeatResponse(
                showSeat,
                showMapper.isBookingAvailable(
                        show,
                        Instant.now()
                )
        );
    }

    // ==================================================
    // PRIVATE HELPER METHODS
    // ==================================================

    private Show findShowById(Long id) {

        return showRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Show not found with id: " + id
                        )
                );
    }

    private Show findShowForUpdate(Long id) {

        return showRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Show not found with id: " + id
                        )
                );
    }

    @jakarta.persistence.PersistenceContext
    private jakarta.persistence.EntityManager entityManager;

    private void refreshShow(Show show) {

        entityManager.refresh(
                show,
                jakarta.persistence.LockModeType.PESSIMISTIC_WRITE
        );
    }

    private Movie findMovieById(Long movieId) {

        return movieRepository.findById(movieId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Movie not found with id: " + movieId
                        )
                );
    }

    private Screen findScreenById(Long screenId) {

        return screenRepository.findById(screenId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Screen not found with id: " + screenId
                        )
                );
    }

    private Screen findScreenForUpdate(Long screenId) {

        Screen screen = screenRepository
                .findByIdForUpdate(screenId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Screen not found with id: " + screenId
                        )
                );

        entityManager.refresh(
                screen,
                jakarta.persistence.LockModeType.PESSIMISTIC_WRITE
        );

        return screen;
    }

    private void validateMovie(Movie movie) {

        if (!movie.isActive()) {
            throw new ResourceConflictException(
                    "Movie is inactive with id: " + movie.getId()
            );
        }
    }

    private void validateScreenHierarchy(Screen screen) {

        if (!screen.isActive()) {
            throw new ResourceConflictException(
                    "Screen is inactive"
            );
        }

        if (!screen.getTheatre().isActive()) {
            throw new ResourceConflictException(
                    "Parent theatre is inactive"
            );
        }

        if (!screen.getTheatre().getCity().isActive()) {
            throw new ResourceConflictException(
                    "Parent city is inactive"
            );
        }
    }

    private void validateStartTime(
            Instant startTime,
            Movie movie) {

        if (startTime == null
                || !startTime.isAfter(Instant.now())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Show start time must be in the future"
            );
        }

        if (startTime.atZone(CINEMA_ZONE)
                .toLocalDate()
                .isBefore(movie.getReleaseDate())) {

            throw new ResourceConflictException(
                    "Show cannot be scheduled before movie release date"
            );
        }
    }

    private void validateSchedule(
            Long screenId,
            Instant startTime,
            Instant endTime,
            Long excludedShowId) {

        Instant startBoundary = startTime.minus(
                cleaningBufferMinutes,
                ChronoUnit.MINUTES
        );

        Instant endBoundary = endTime.plus(
                cleaningBufferMinutes,
                ChronoUnit.MINUTES
        );

        long overlappingShows;

        if (excludedShowId == null) {

            overlappingShows = showRepository
                    .countOverlappingShows(
                            screenId,
                            startBoundary,
                            endBoundary,
                            ShowStatus.CANCELLED
                    );

        } else {

            overlappingShows = showRepository
                    .countOverlappingShowsExcludingCurrent(
                            screenId,
                            excludedShowId,
                            startBoundary,
                            endBoundary,
                            ShowStatus.CANCELLED
                    );
        }

        if (overlappingShows > 0) {

            throw new ResourceConflictException(
                    "Show overlaps with an existing show "
                    + "or violates the cleaning buffer of "
                    + cleaningBufferMinutes
                    + " minutes"
            );
        }
    }

    private BigDecimal resolveSeatPrice(
            Show show,
            SeatType seatType) {

        return switch (seatType) {

            case SILVER -> show.getSilverPrice();

            case GOLD -> show.getGoldPrice();

            case PLATINUM -> show.getPlatinumPrice();
        };
    }

    private void validateNoReservations(Long showId) {

        boolean hasReservations = showSeatRepository
                .existsByShow_IdAndStatusIn(
                        showId,
                        List.of(
                                ShowSeatStatus.LOCKED,
                                ShowSeatStatus.BOOKED
                        )
                );

        if (hasReservations) {

            throw new ResourceConflictException(
                    "Show contains reserved or booked seats"
            );
        }
    }

    private void validateStatusTransition(
            ShowStatus current,
            ShowStatus target) {

        boolean valid = switch (current) {

            case SCHEDULED ->
                    target == ShowStatus.BOOKING_OPEN
                    || target == ShowStatus.BOOKING_CLOSED
                    || target == ShowStatus.CANCELLED;

            case BOOKING_OPEN ->
                    target == ShowStatus.BOOKING_CLOSED
                    || target == ShowStatus.CANCELLED;

            case BOOKING_CLOSED ->
                    target == ShowStatus.IN_PROGRESS
                    || target == ShowStatus.COMPLETED
                    || target == ShowStatus.CANCELLED;

            case IN_PROGRESS ->
                    target == ShowStatus.COMPLETED;

            case COMPLETED, CANCELLED -> false;
        };

        if (!valid) {

            throw new ResourceConflictException(
                    "Invalid show status transition: "
                            + current + " -> " + target
            );
        }
    }

    private PageResponse<ShowResponse> toPageResponse(
            Page<Show> page) {

        return PageResponse.from(
                page.map(showMapper::toResponse)
        );
    }

    private Pageable defaultPageable(
            int page,
            int size) {

        return buildPageable(
                page,
                size,
                "startTime",
                "asc"
        );
    }

    private Pageable buildPageable(
            int page,
            int size,
            String sortBy,
            String direction) {

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and 100"
            );
        }

        if ((long) page * size > Integer.MAX_VALUE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Pagination offset is too large"
            );
        }

        if (sortBy == null
                || !ALLOWED_SORT_FIELDS.contains(sortBy)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sort field: " + sortBy
            );
        }

        if (!"asc".equalsIgnoreCase(direction)
                && !"desc".equalsIgnoreCase(direction)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sort direction must be asc or desc"
            );
        }

        Sort sort = Sort.by(
                Sort.Direction.fromString(direction),
                sortBy
        );

        if (!"id".equals(sortBy)) {
            sort = sort.and(
                    Sort.by("id").ascending()
            );
        }

        return PageRequest.of(page, size, sort);
    }
}
