
package com.abhi_project.book_my_show.city.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.abhi_project.book_my_show.city.dto.CityRequest;
import com.abhi_project.book_my_show.city.dto.CityResponse;
import com.abhi_project.book_my_show.city.service.CityService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/cities")
public class CityController {

    private final CityService cityService;

    public CityController(CityService cityService) {
        this.cityService = cityService;
    }

    @PostMapping
    public ResponseEntity<CityResponse> createCity(
            @Valid @RequestBody CityRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(cityService.createCity(request));
    }

    @GetMapping
    public ResponseEntity<List<CityResponse>> getAllCities() {

        return ResponseEntity.ok(cityService.getAllCities());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CityResponse> getCityById(
            @Positive @PathVariable Long id) {

        return ResponseEntity.ok(cityService.getCityById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CityResponse> updateCity(
            @Positive @PathVariable Long id,
            @Valid @RequestBody CityRequest request) {

        return ResponseEntity.ok(
                cityService.updateCity(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCity(
            @Positive @PathVariable Long id) {

        cityService.deleteCity(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/active")
    public ResponseEntity<List<CityResponse>> getActiveCities() {

        return ResponseEntity.ok(cityService.getActiveCities());
    }

    @GetMapping("/search")
    public ResponseEntity<List<CityResponse>> searchCities(
            @NotBlank @RequestParam String name) {

        return ResponseEntity.ok(
                cityService.searchCities(name)
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<CityResponse> updateCityStatus(
            @Positive @PathVariable Long id,
            @RequestParam boolean active) {

        return ResponseEntity.ok(
                cityService.updateCityStatus(id, active)
        );
    }
}
