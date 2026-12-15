
package com.abhi_project.book_my_show.screen.controller;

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
import com.abhi_project.book_my_show.screen.dto.ScreenRequest;
import com.abhi_project.book_my_show.screen.dto.ScreenResponse;
import com.abhi_project.book_my_show.screen.enums.ScreenType;
import com.abhi_project.book_my_show.screen.service.ScreenService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/screens")
public class ScreenController {

    private final ScreenService screenService;

    public ScreenController(ScreenService screenService) {
        this.screenService = screenService;
    }

    @PostMapping
    public ResponseEntity<ScreenResponse> createScreen(
            @Valid @RequestBody ScreenRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(screenService.createScreen(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ScreenResponse> getScreenById(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(
                screenService.getScreenById(id)
        );
    }

    @GetMapping
    public ResponseEntity<PageResponse<ScreenResponse>> getAllScreens(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                screenService.getAllScreens(
                        page, size, sortBy, direction
                )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ScreenResponse> updateScreen(
            @PathVariable @Positive Long id,
            @Valid @RequestBody ScreenRequest request) {

        return ResponseEntity.ok(
                screenService.updateScreen(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteScreen(
            @PathVariable @Positive Long id) {

        screenService.deleteScreen(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/active")
    public ResponseEntity<PageResponse<ScreenResponse>> getActiveScreens(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                screenService.getActiveScreens(
                        page, size, sortBy, direction
                )
        );
    }

    @GetMapping("/theatre/{theatreId}")
    public ResponseEntity<PageResponse<ScreenResponse>> getScreensByTheatre(
            @PathVariable @Positive Long theatreId,
            @RequestParam(defaultValue = "true") boolean activeOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                screenService.getScreensByTheatre(
                        theatreId, activeOnly,
                        page, size, sortBy, direction
                )
        );
    }

    @GetMapping("/type")
    public ResponseEntity<PageResponse<ScreenResponse>> getScreensByType(
            @RequestParam ScreenType screenType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                screenService.getScreensByType(
                        screenType,
                        page, size, sortBy, direction
                )
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ScreenResponse> updateScreenStatus(
            @PathVariable @Positive Long id,
            @RequestParam boolean active) {

        return ResponseEntity.ok(
                screenService.updateScreenStatus(id, active)
        );
    }
}
