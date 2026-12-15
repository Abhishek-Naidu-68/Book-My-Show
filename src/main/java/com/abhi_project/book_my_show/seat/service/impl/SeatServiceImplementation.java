
package com.abhi_project.book_my_show.seat.service.impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
import com.abhi_project.book_my_show.screen.entity.Screen;
import com.abhi_project.book_my_show.screen.repository.ScreenRepository;
import com.abhi_project.book_my_show.seat.dto.BulkSeatRequest;
import com.abhi_project.book_my_show.seat.dto.BulkSeatResponse;
import com.abhi_project.book_my_show.seat.dto.BulkSeatRowRequest;
import com.abhi_project.book_my_show.seat.dto.ScreenCapacityResponse;
import com.abhi_project.book_my_show.seat.dto.SeatRequest;
import com.abhi_project.book_my_show.seat.dto.SeatResponse;
import com.abhi_project.book_my_show.seat.dto.SeatUpdateRequest;
import com.abhi_project.book_my_show.seat.entity.Seat;
import com.abhi_project.book_my_show.seat.enums.SeatType;
import com.abhi_project.book_my_show.seat.mapper.SeatMapper;
import com.abhi_project.book_my_show.seat.repository.SeatRepository;
import com.abhi_project.book_my_show.seat.service.SeatService;
import com.abhi_project.book_my_show.theater.entity.Theatre;

@Service
public class SeatServiceImplementation implements SeatService {

    private final SeatRepository seatRepository;
    private final ScreenRepository screenRepository;
    private final SeatMapper seatMapper;

    private static final int MAX_SEATS_PER_SCREEN = 1000;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "rowLabel",
            "seatNumber",
            "seatType",
            "createdAt",
            "updatedAt"
    );

    public SeatServiceImplementation(
            SeatRepository seatRepository,
            ScreenRepository screenRepository,
            SeatMapper seatMapper) {

        this.seatRepository = seatRepository;
        this.screenRepository = screenRepository;
        this.seatMapper = seatMapper;
    }

    // ==================================================
    // 1. CREATE INDIVIDUAL SEAT
    // ==================================================

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public SeatResponse createSeat(SeatRequest request) {

        Screen screen = findActiveScreenForUpdate(
                request.screenId()
        );

        boolean exists = seatRepository
                .existsByScreen_IdAndRowLabelAndSeatNumber(
                        screen.getId(),
                        request.rowLabel(),
                        request.seatNumber()
                );

        if (exists) {
            throw new ResourceConflictException(
                    "Seat already exists in this screen: "
                            + request.rowLabel()
                            + request.seatNumber()
            );
        }

        validateScreenCapacity(screen.getId(), 1);

        Seat seat = seatMapper.toEntity(request, screen);

        Seat savedSeat = seatRepository.save(seat);

        return seatMapper.toResponse(savedSeat);
    }

    // ==================================================
    // 2. GET SEAT BY ID
    // ==================================================

    @Override
    @Transactional(readOnly = true)
    public SeatResponse getSeatById(Long id) {

        Seat seat = findSeatById(id);

        return seatMapper.toResponse(seat);
    }

    // ==================================================
    // 3. GET ALL SEATS WITH PAGINATION
    // ==================================================

    @Override
    @Transactional(readOnly = true)
    public PageResponse<SeatResponse> getAllSeats(
            int page,
            int size,
            String sortBy,
            String direction) {

        Pageable pageable = buildPageable(
                page,
                size,
                sortBy,
                direction
        );

        Page<SeatResponse> seatPage = seatRepository
                .findAll(pageable)
                .map(seatMapper::toResponse);

        return PageResponse.from(seatPage);
    }

    // ==================================================
    // 4. UPDATE SEAT CATEGORY
    // ==================================================

    @Override
    @Transactional
    public SeatResponse updateSeat(
            Long id,
            SeatUpdateRequest request) {

        Seat seat = findSeatById(id);

        findActiveScreenById(
                seat.getScreen().getId()
        );

        seatMapper.updateEntity(request, seat);

        seatRepository.flush();

        return seatMapper.toResponse(seat);
    }

    // ==================================================
    // 5. SOFT DELETE SEAT
    // ==================================================

    @Override
    @Transactional
    public void deleteSeat(Long id) {

        Seat seat = findSeatById(id);

        seat.setActive(false);
    }

    // ==================================================
    // 6. UPDATE SEAT STATUS
    // ==================================================

    @Override
    @Transactional
    public SeatResponse updateSeatStatus(
            Long id,
            boolean active) {

        Seat seat = findSeatById(id);

        if (active) {

            findActiveScreenById(
                    seat.getScreen().getId()
            );
        }

        seat.setActive(active);

        seatRepository.flush();

        return seatMapper.toResponse(seat);
    }

    // ==================================================
    // 7. BULK SEAT GENERATION
    // ==================================================

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BulkSeatResponse generateSeats(
            BulkSeatRequest request) {

        // Validate duplicate rows within the request

        Set<String> requestedRows = new HashSet<>();

        int totalRequestedSeats = 0;

        for (BulkSeatRowRequest row : request.rows()) {

            if (!requestedRows.add(row.rowLabel())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Duplicate row in request: "
                                + row.rowLabel()
                );
            }

            totalRequestedSeats += row.seatCount();
        }

        // Reject oversized requests

        if (totalRequestedSeats > MAX_SEATS_PER_SCREEN) {

            throw new ResourceConflictException(
                    "Requested seats exceed maximum screen capacity of "
                            + MAX_SEATS_PER_SCREEN
            );
        }

        // Acquire pessimistic lock and validate hierarchy

        Screen screen = findActiveScreenForUpdate(
                request.screenId()
        );

        // Validate available physical capacity

        validateScreenCapacity(
                screen.getId(),
                totalRequestedSeats
        );

        // Retrieve existing seats in requested rows

        List<Seat> existingSeats = seatRepository
                .findByScreen_IdAndRowLabelIn(
                        screen.getId(),
                        new ArrayList<>(requestedRows)
                );

        // Store existing seat labels for fast lookup

        Set<String> existingSeatLabels = new HashSet<>();

        for (Seat existingSeat : existingSeats) {

            existingSeatLabels.add(
                    existingSeat.getSeatLabel()
            );
        }

        // Generate new seat entities

        List<Seat> seatsToCreate = new ArrayList<>(
                totalRequestedSeats
        );

        for (BulkSeatRowRequest row : request.rows()) {

            for (int number = 1;
                    number <= row.seatCount();
                    number++) {

                String seatLabel = row.rowLabel() + number;

                if (existingSeatLabels.contains(seatLabel)) {

                    throw new ResourceConflictException(
                            "Seat already exists in this screen: "
                                    + seatLabel
                    );
                }

                Seat seat = new Seat(
                        row.rowLabel(),
                        number,
                        row.seatType(),
                        screen
                );

                seatsToCreate.add(seat);
            }
        }

        // Persist all generated seats

        List<Seat> savedSeats = seatRepository
                .saveAllAndFlush(seatsToCreate);

        // Convert entities into response DTOs

        List<SeatResponse> seatResponses = savedSeats
                .stream()
                .map(seatMapper::toResponse)
                .toList();

        return new BulkSeatResponse(
                screen.getId(),
                screen.getName(),
                seatResponses.size(),
                seatResponses
        );
    }

    // ==================================================
    // 8. GET SEATS BY SCREEN
    // ==================================================

    @Override
    @Transactional(readOnly = true)
    public List<SeatResponse> getSeatsByScreen(
            Long screenId,
            boolean activeOnly) {

        Screen screen = findScreenById(screenId);

        List<Seat> seats;

        if (activeOnly) {

            if (!isScreenAvailable(screen)) {

                return List.of();
            }

            seats = seatRepository
                    .findByScreen_IdAndActiveTrueOrderByRowLabelAscSeatNumberAsc(
                            screenId
                    );

        } else {

            seats = seatRepository
                    .findByScreen_IdOrderByRowLabelAscSeatNumberAsc(
                            screenId
                    );
        }

        return seats.stream()
                .map(seatMapper::toResponse)
                .toList();
    }

    // ==================================================
    // 9. GET SEATS BY CATEGORY
    // ==================================================

    @Override
    @Transactional(readOnly = true)
    public List<SeatResponse> getSeatsByType(
            Long screenId,
            SeatType seatType) {

        findScreenById(screenId);

        return seatRepository
                .findByScreen_IdAndSeatTypeOrderByRowLabelAscSeatNumberAsc(
                        screenId,
                        seatType
                )
                .stream()
                .map(seatMapper::toResponse)
                .toList();
    }

    // ==================================================
    // 10. GET SCREEN CAPACITY
    // ==================================================

    @Override
    @Transactional(readOnly = true)
    public ScreenCapacityResponse getScreenCapacity(
            Long screenId) {

        Screen screen = findScreenById(screenId);

        List<Seat> seats = seatRepository
                .findByScreen_IdOrderByRowLabelAscSeatNumberAsc(
                        screenId
                );

        long totalSeats = seats.size();

        long activeSeats = 0;
        long silverSeats = 0;
        long goldSeats = 0;
        long platinumSeats = 0;

        for (Seat seat : seats) {

            if (seat.isActive()) {

                activeSeats++;
            }

            switch (seat.getSeatType()) {

                case SILVER -> silverSeats++;

                case GOLD -> goldSeats++;

                case PLATINUM -> platinumSeats++;
            }
        }

        long inactiveSeats = totalSeats - activeSeats;

        boolean screenAvailable = isScreenAvailable(screen);

        long operationalSeats = screenAvailable
                ? activeSeats
                : 0;

        return new ScreenCapacityResponse(
                screen.getId(),
                screen.getName(),
                totalSeats,
                activeSeats,
                inactiveSeats,
                silverSeats,
                goldSeats,
                platinumSeats,
                screenAvailable,
                operationalSeats
        );
    }

    // ==================================================
    // PRIVATE HELPER METHODS
    // ==================================================

    // 1. Find seat by ID

    private Seat findSeatById(Long id) {

        return seatRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Seat not found with id: " + id
                ));
    }

    // 2. Find screen by ID

    private Screen findScreenById(Long screenId) {

        return screenRepository.findById(screenId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Screen not found with id: " + screenId
                ));
    }

    // 3. Find active screen

    private Screen findActiveScreenById(Long screenId) {

        Screen screen = findScreenById(screenId);

        validateScreenHierarchy(screen);

        return screen;
    }

    // 4. Find active screen with pessimistic locking

    private Screen findActiveScreenForUpdate(Long screenId) {

        Screen screen = screenRepository
                .findByIdForUpdate(screenId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Screen not found with id: " + screenId
                ));

        validateScreenHierarchy(screen);

        return screen;
    }

    // 5. Validate screen hierarchy

    private void validateScreenHierarchy(Screen screen) {

        if (!screen.isActive()) {

            throw new ResourceConflictException(
                    "Screen is inactive with id: "
                            + screen.getId()
            );
        }

        Theatre theatre = screen.getTheatre();

        if (!theatre.isActive()) {

            throw new ResourceConflictException(
                    "Parent theatre is inactive with id: "
                            + theatre.getId()
            );
        }

        if (!theatre.getCity().isActive()) {

            throw new ResourceConflictException(
                    "Parent city is inactive with id: "
                            + theatre.getCity().getId()
            );
        }
    }

    // 6. Calculate screen operational availability

    private boolean isScreenAvailable(Screen screen) {

        Theatre theatre = screen.getTheatre();

        return screen.isActive()
                && theatre.isActive()
                && theatre.getCity().isActive();
    }

    // 7. Validate maximum screen capacity

    private void validateScreenCapacity(
            Long screenId,
            int requestedSeats) {

        long existingSeats = seatRepository
                .countByScreen_Id(screenId);

        if (existingSeats + requestedSeats
                > MAX_SEATS_PER_SCREEN) {

            throw new ResourceConflictException(
                    "Screen capacity cannot exceed "
                            + MAX_SEATS_PER_SCREEN
                            + " seats"
            );
        }
    }

    // 8. Build pagination and sorting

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

        if ("rowLabel".equals(sortBy)) {

            sort = sort.and(
                    Sort.by("seatNumber").ascending()
            );
        }

        if (!"id".equals(sortBy)) {

            sort = sort.and(
                    Sort.by("id").ascending()
            );
        }

        return PageRequest.of(page, size, sort);
    }
}
