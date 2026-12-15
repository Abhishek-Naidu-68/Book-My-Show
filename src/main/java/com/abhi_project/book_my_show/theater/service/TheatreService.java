
package com.abhi_project.book_my_show.theater.service;

import com.abhi_project.book_my_show.common.dto.PageResponse;
import com.abhi_project.book_my_show.theater.dto.TheatreRequest;
import com.abhi_project.book_my_show.theater.dto.TheatreResponse;

public interface TheatreService {

    TheatreResponse createTheatre(TheatreRequest request);

    TheatreResponse getTheatreById(Long id);

    PageResponse<TheatreResponse> getAllTheatres(
            int page, int size, String sortBy, String direction);

    TheatreResponse updateTheatre(
            Long id, TheatreRequest request);

    void deleteTheatre(Long id);

    PageResponse<TheatreResponse> getActiveTheatres(
            int page, int size, String sortBy, String direction);

    PageResponse<TheatreResponse> getTheatresByCity(
            Long cityId, boolean activeOnly,
            int page, int size, String sortBy, String direction);

    PageResponse<TheatreResponse> searchTheatres(
            String name,
            int page, int size, String sortBy, String direction);

    TheatreResponse updateTheatreStatus(
            Long id, boolean active);
}
