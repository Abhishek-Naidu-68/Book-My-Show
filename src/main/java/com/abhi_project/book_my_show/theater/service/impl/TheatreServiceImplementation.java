
package com.abhi_project.book_my_show.theater.service.impl;

import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.abhi_project.book_my_show.city.entity.City;
import com.abhi_project.book_my_show.city.repository.CityRepository;
import com.abhi_project.book_my_show.common.dto.PageResponse;
import com.abhi_project.book_my_show.common.exception.ResourceConflictException;
import com.abhi_project.book_my_show.common.exception.ResourceNotFoundException;
import com.abhi_project.book_my_show.theater.dto.TheatreRequest;
import com.abhi_project.book_my_show.theater.dto.TheatreResponse;
import com.abhi_project.book_my_show.theater.entity.Theatre;
import com.abhi_project.book_my_show.theater.mapper.TheatreMapper;
import com.abhi_project.book_my_show.theater.repository.TheatreRepository;
import com.abhi_project.book_my_show.theater.service.TheatreService;

@Service
public class TheatreServiceImplementation implements TheatreService {

    private final TheatreRepository theatreRepository;
    private final CityRepository cityRepository;
    private final TheatreMapper theatreMapper;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "name",
            "postalCode",
            "createdAt",
            "updatedAt"
    );

    public TheatreServiceImplementation(
            TheatreRepository theatreRepository,
            CityRepository cityRepository,
            TheatreMapper theatreMapper) {

        this.theatreRepository = theatreRepository;
        this.cityRepository = cityRepository;
        this.theatreMapper = theatreMapper;
    }

    @Override
    @Transactional
    public TheatreResponse createTheatre(TheatreRequest request) {

        City city = findActiveCityById(request.cityId());

        boolean exists = theatreRepository
                .existsByNameIgnoreCaseAndAddressIgnoreCaseAndCity_Id(
                        request.name(),
                        request.address(),
                        city.getId()
                );

        if (exists) {
            throw new ResourceConflictException(
                    "Theatre already exists: " + request.name()
            );
        }

        Theatre theatre = theatreMapper.toEntity(request, city);

        Theatre savedTheatre = theatreRepository.save(theatre);

        return theatreMapper.toResponse(savedTheatre);
    }

    @Override
    @Transactional(readOnly = true)
    public TheatreResponse getTheatreById(Long id) {

        Theatre theatre = findTheatreById(id);

        return theatreMapper.toResponse(theatre);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TheatreResponse> getAllTheatres(
            int page, int size, String sortBy, String direction) {

        Pageable pageable = buildPageable(
                page, size, sortBy, direction
        );

        Page<TheatreResponse> theatrePage = theatreRepository
                .findAll(pageable)
                .map(theatreMapper::toResponse);

        return PageResponse.from(theatrePage);
    }

    @Override
    @Transactional
    public TheatreResponse updateTheatre(
            Long id, TheatreRequest request) {

        Theatre theatre = findTheatreById(id);

        if (!theatre.getCity().getId().equals(request.cityId())) {
            throw new ResourceConflictException(
                    "Changing the city of an existing theatre is not allowed"
            );
        }

        City city = findActiveCityById(request.cityId());

        boolean exists = theatreRepository
                .existsByNameIgnoreCaseAndAddressIgnoreCaseAndCity_IdAndIdNot(
                        request.name(),
                        request.address(),
                        city.getId(),
                        id
                );

        if (exists) {
            throw new ResourceConflictException(
                    "Theatre already exists: " + request.name()
            );
        }

        theatreMapper.updateEntity(request, theatre, city);

        theatreRepository.flush();

        return theatreMapper.toResponse(theatre);
    }

    @Override
    @Transactional
    public void deleteTheatre(Long id) {

        Theatre theatre = findTheatreById(id);

        theatre.setActive(false);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TheatreResponse> getActiveTheatres(
            int page, int size, String sortBy, String direction) {

        Pageable pageable = buildPageable(
                page, size, sortBy, direction
        );

        Page<TheatreResponse> theatrePage = theatreRepository
                .findByActiveTrueAndCity_ActiveTrue(pageable)
                .map(theatreMapper::toResponse);

        return PageResponse.from(theatrePage);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TheatreResponse> getTheatresByCity(
            Long cityId, boolean activeOnly,
            int page, int size, String sortBy, String direction) {

        findCityById(cityId);

        Pageable pageable = buildPageable(
                page, size, sortBy, direction
        );

        Page<Theatre> theatrePage;

        if (activeOnly) {
            theatrePage = theatreRepository
                    .findByCity_IdAndActiveTrueAndCity_ActiveTrue(
                            cityId, pageable
                    );
        } else {
            theatrePage = theatreRepository
                    .findByCity_Id(cityId, pageable);
        }

        return PageResponse.from(
                theatrePage.map(theatreMapper::toResponse)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TheatreResponse> searchTheatres(
            String name,
            int page, int size, String sortBy, String direction) {

        Pageable pageable = buildPageable(
                page, size, sortBy, direction
        );

        Page<TheatreResponse> theatrePage = theatreRepository
                .findByNameContainingIgnoreCase(name.strip(), pageable)
                .map(theatreMapper::toResponse);

        return PageResponse.from(theatrePage);
    }

    @Override
    @Transactional
    public TheatreResponse updateTheatreStatus(
            Long id, boolean active) {

        Theatre theatre = findTheatreById(id);

        if (active) {
            findActiveCityById(theatre.getCity().getId());
        }

        theatre.setActive(active);

        theatreRepository.flush();

        return theatreMapper.toResponse(theatre);
    }

    private Theatre findTheatreById(Long id) {

        return theatreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Theatre not found with id: " + id
                ));
    }

    private City findCityById(Long cityId) {

        return cityRepository.findById(cityId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "City not found with id: " + cityId
                ));
    }

    private City findActiveCityById(Long cityId) {

        City city = findCityById(cityId);

        if (!city.isActive()) {
            throw new ResourceConflictException(
                    "City is inactive with id: " + cityId
            );
        }

        return city;
    }

    private Pageable buildPageable(
            int page, int size, String sortBy, String direction) {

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

        if (sortBy == null || !ALLOWED_SORT_FIELDS.contains(sortBy)) {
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
                Sort.Direction.fromString(direction), sortBy
        );

        if (!"id".equals(sortBy)) {
            sort = sort.and(Sort.by("id").ascending());
        }

        return PageRequest.of(page, size, sort);
    }
}
