
package com.abhi_project.book_my_show.screen.service.impl;

import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.abhi_project.book_my_show.common.dto.PageResponse;
import com.abhi_project.book_my_show.common.exception.ResourceConflictException;
import com.abhi_project.book_my_show.common.exception.ResourceNotFoundException;
import com.abhi_project.book_my_show.screen.dto.ScreenRequest;
import com.abhi_project.book_my_show.screen.dto.ScreenResponse;
import com.abhi_project.book_my_show.screen.entity.Screen;
import com.abhi_project.book_my_show.screen.enums.ScreenType;
import com.abhi_project.book_my_show.screen.mapper.ScreenMapper;
import com.abhi_project.book_my_show.screen.repository.ScreenRepository;
import com.abhi_project.book_my_show.screen.service.ScreenService;
import com.abhi_project.book_my_show.theater.entity.Theatre;
import com.abhi_project.book_my_show.theater.repository.TheatreRepository;

@Service
public class ScreenServiceImplementation implements ScreenService {

    private final ScreenRepository screenRepository;
    private final TheatreRepository theatreRepository;
    private final ScreenMapper screenMapper;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "name",
            "screenType",
            "createdAt",
            "updatedAt"
    );

    public ScreenServiceImplementation(
            ScreenRepository screenRepository,
            TheatreRepository theatreRepository,
            ScreenMapper screenMapper) {

        this.screenRepository = screenRepository;
        this.theatreRepository = theatreRepository;
        this.screenMapper = screenMapper;
    }

    @Override
    @Transactional
    public ScreenResponse createScreen(ScreenRequest request) {

        Theatre theatre = findActiveTheatreById(
                request.theatreId()
        );

        boolean exists = screenRepository
                .existsByNameIgnoreCaseAndTheatre_Id(
                        request.name(),
                        theatre.getId()
                );

        if (exists) {
            throw new ResourceConflictException(
                    "Screen already exists in this theatre: "
                            + request.name()
            );
        }

        Screen screen = screenMapper.toEntity(request, theatre);

        Screen savedScreen = screenRepository.save(screen);

        return screenMapper.toResponse(savedScreen);
    }

    @Override
    @Transactional(readOnly = true)
    public ScreenResponse getScreenById(Long id) {

        Screen screen = findScreenById(id);

        return screenMapper.toResponse(screen);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ScreenResponse> getAllScreens(
            int page, int size, String sortBy, String direction) {

        Pageable pageable = buildPageable(
                page, size, sortBy, direction
        );

        Page<ScreenResponse> screenPage = screenRepository
                .findAll(pageable)
                .map(screenMapper::toResponse);

        return PageResponse.from(screenPage);
    }

    @Override
    @Transactional
    public ScreenResponse updateScreen(
            Long id, ScreenRequest request) {

        Screen screen = findScreenById(id);

        if (!screen.getTheatre().getId()
                .equals(request.theatreId())) {

            throw new ResourceConflictException(
                    "Changing the theatre of an existing screen "
                            + "is not allowed"
            );
        }

        Theatre theatre = findActiveTheatreById(
                request.theatreId()
        );

        boolean exists = screenRepository
                .existsByNameIgnoreCaseAndTheatre_IdAndIdNot(
                        request.name(),
                        theatre.getId(),
                        id
                );

        if (exists) {
            throw new ResourceConflictException(
                    "Screen already exists in this theatre: "
                            + request.name()
            );
        }

        screenMapper.updateEntity(request, screen);

        screenRepository.flush();

        return screenMapper.toResponse(screen);
    }

    @Override
    @Transactional
    public void deleteScreen(Long id) {

        Screen screen = findScreenById(id);

        screen.setActive(false);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ScreenResponse> getActiveScreens(
            int page, int size, String sortBy, String direction) {

        Pageable pageable = buildPageable(
                page, size, sortBy, direction
        );

        Page<ScreenResponse> screenPage = screenRepository
                .findByActiveTrueAndTheatre_ActiveTrueAndTheatre_City_ActiveTrue(
                        pageable
                )
                .map(screenMapper::toResponse);

        return PageResponse.from(screenPage);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ScreenResponse> getScreensByTheatre(
            Long theatreId, boolean activeOnly,
            int page, int size, String sortBy, String direction) {

        findTheatreById(theatreId);

        Pageable pageable = buildPageable(
                page, size, sortBy, direction
        );

        Page<Screen> screenPage;

        if (activeOnly) {
            screenPage = screenRepository
                    .findByTheatre_IdAndActiveTrueAndTheatre_ActiveTrueAndTheatre_City_ActiveTrue(
                            theatreId, pageable
                    );
        } else {
            screenPage = screenRepository
                    .findByTheatre_Id(theatreId, pageable);
        }

        return PageResponse.from(
                screenPage.map(screenMapper::toResponse)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ScreenResponse> getScreensByType(
            ScreenType screenType,
            int page, int size, String sortBy, String direction) {

        Pageable pageable = buildPageable(
                page, size, sortBy, direction
        );

        Page<ScreenResponse> screenPage = screenRepository
                .findByScreenType(screenType, pageable)
                .map(screenMapper::toResponse);

        return PageResponse.from(screenPage);
    }

    @Override
    @Transactional
    public ScreenResponse updateScreenStatus(
            Long id, boolean active) {

        Screen screen = findScreenById(id);

        if (active) {
            findActiveTheatreById(
                    screen.getTheatre().getId()
            );
        }

        screen.setActive(active);

        screenRepository.flush();

        return screenMapper.toResponse(screen);
    }

    private Screen findScreenById(Long id) {

        return screenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Screen not found with id: " + id
                ));
    }

    private Theatre findTheatreById(Long theatreId) {

        return theatreRepository.findById(theatreId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Theatre not found with id: " + theatreId
                ));
    }

    private Theatre findActiveTheatreById(Long theatreId) {

        Theatre theatre = findTheatreById(theatreId);

        if (!theatre.isActive()) {
            throw new ResourceConflictException(
                    "Theatre is inactive with id: " + theatreId
            );
        }

        if (!theatre.getCity().isActive()) {
            throw new ResourceConflictException(
                    "Parent city is inactive with id: "
                            + theatre.getCity().getId()
            );
        }

        return theatre;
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
