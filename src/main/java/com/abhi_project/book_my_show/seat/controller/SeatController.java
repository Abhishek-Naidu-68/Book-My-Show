
package com.abhi_project.book_my_show.seat.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.abhi_project.book_my_show.common.dto.PageResponse;
import com.abhi_project.book_my_show.seat.dto.BulkSeatRequest;
import com.abhi_project.book_my_show.seat.dto.BulkSeatResponse;
import com.abhi_project.book_my_show.seat.dto.ScreenCapacityResponse;
import com.abhi_project.book_my_show.seat.dto.SeatRequest;
import com.abhi_project.book_my_show.seat.dto.SeatResponse;
import com.abhi_project.book_my_show.seat.dto.SeatUpdateRequest;
import com.abhi_project.book_my_show.seat.enums.SeatType;
import com.abhi_project.book_my_show.seat.service.SeatService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/seats")
public class SeatController {

    private final SeatService seatService;

    public SeatController(SeatService seatService) {
        this.seatService = seatService;
    }

    // 1. Create individual seat

    @PostMapping
    public ResponseEntity<SeatResponse> createSeat(
            @Valid @RequestBody SeatRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(seatService.createSeat(request));
    }

    // 2. Get seat by ID

    @GetMapping("/{id}")
    public ResponseEntity<SeatResponse> getSeatById(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(
                seatService.getSeatById(id)
        );
    }

    // 3. Get all seats with pagination

    @GetMapping
    public ResponseEntity<PageResponse<SeatResponse>> getAllSeats(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "rowLabel") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                seatService.getAllSeats(
                        page,
                        size,
                        sortBy,
                        direction
                )
        );
    }

    // 4. Update seat category

    @PutMapping("/{id}")
    public ResponseEntity<SeatResponse> updateSeat(
            @PathVariable @Positive Long id,
            @Valid @RequestBody SeatUpdateRequest request) {

        return ResponseEntity.ok(
                seatService.updateSeat(id, request)
        );
    }

    // 5. Soft delete seat

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSeat(
            @PathVariable @Positive Long id) {

        seatService.deleteSeat(id);

        return ResponseEntity.noContent().build();
    }

    // 6. Activate or deactivate seat

    @PatchMapping("/{id}/status")
    public ResponseEntity<SeatResponse> updateSeatStatus(
            @PathVariable @Positive Long id,
            @RequestParam boolean active) {

        return ResponseEntity.ok(
                seatService.updateSeatStatus(id, active)
        );
    }

    // 7. Generate seats in bulk

    @PostMapping("/bulk")
    public ResponseEntity<BulkSeatResponse> generateSeats(
            @Valid @RequestBody BulkSeatRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(seatService.generateSeats(request));
    }

    // 8. Get seating layout by screen

    @GetMapping("/screen/{screenId}")
    public ResponseEntity<List<SeatResponse>> getSeatsByScreen(
            @PathVariable @Positive Long screenId,
            @RequestParam(defaultValue = "true") boolean activeOnly) {

        return ResponseEntity.ok(
                seatService.getSeatsByScreen(
                        screenId,
                        activeOnly
                )
        );
    }

    // 9. Get seats by category

    @GetMapping("/screen/{screenId}/type")
    public ResponseEntity<List<SeatResponse>> getSeatsByType(
            @PathVariable @Positive Long screenId,
            @RequestParam SeatType seatType) {

        return ResponseEntity.ok(
                seatService.getSeatsByType(
                        screenId,
                        seatType
                )
        );
    }

    // 10. Get screen capacity

    @GetMapping("/screen/{screenId}/capacity")
    public ResponseEntity<ScreenCapacityResponse> getScreenCapacity(
            @PathVariable @Positive Long screenId) {

        return ResponseEntity.ok(
                seatService.getScreenCapacity(screenId)
        );
    }
}
