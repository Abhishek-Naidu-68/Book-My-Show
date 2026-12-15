
package com.abhi_project.book_my_show.theater.controller;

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
import com.abhi_project.book_my_show.theater.dto.TheatreRequest;
import com.abhi_project.book_my_show.theater.dto.TheatreResponse;
import com.abhi_project.book_my_show.theater.service.TheatreService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/theatres")
public class TheatreController {

    private final TheatreService theatreService;

    public TheatreController(TheatreService theatreService) {
        this.theatreService = theatreService;
    }

    @PostMapping
    public ResponseEntity<TheatreResponse> createTheatre(
            @Valid @RequestBody TheatreRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(theatreService.createTheatre(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TheatreResponse> getTheatreById(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(
                theatreService.getTheatreById(id)
        );
    }

    @GetMapping
    public ResponseEntity<PageResponse<TheatreResponse>> getAllTheatres(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                theatreService.getAllTheatres(
                        page, size, sortBy, direction
                )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<TheatreResponse> updateTheatre(
            @PathVariable @Positive Long id,
            @Valid @RequestBody TheatreRequest request) {

        return ResponseEntity.ok(
                theatreService.updateTheatre(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTheatre(
            @PathVariable @Positive Long id) {

        theatreService.deleteTheatre(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/active")
    public ResponseEntity<PageResponse<TheatreResponse>> getActiveTheatres(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                theatreService.getActiveTheatres(
                        page, size, sortBy, direction
                )
        );
    }

    @GetMapping("/city/{cityId}")
    public ResponseEntity<PageResponse<TheatreResponse>> getTheatresByCity(
            @PathVariable @Positive Long cityId,
            @RequestParam(defaultValue = "true") boolean activeOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                theatreService.getTheatresByCity(
                        cityId, activeOnly,
                        page, size, sortBy, direction
                )
        );
    }

    @GetMapping("/search")
    public ResponseEntity<PageResponse<TheatreResponse>> searchTheatres(
            @RequestParam @NotBlank String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                theatreService.searchTheatres(
                        name, page, size, sortBy, direction
                )
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TheatreResponse> updateTheatreStatus(
            @PathVariable @Positive Long id,
            @RequestParam boolean active) {

        return ResponseEntity.ok(
                theatreService.updateTheatreStatus(id, active)
        );
    }
}
