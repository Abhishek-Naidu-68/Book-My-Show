
package com.abhi_project.book_my_show.screen.service;

import com.abhi_project.book_my_show.common.dto.PageResponse;
import com.abhi_project.book_my_show.screen.dto.ScreenRequest;
import com.abhi_project.book_my_show.screen.dto.ScreenResponse;
import com.abhi_project.book_my_show.screen.enums.ScreenType;

public interface ScreenService {

    ScreenResponse createScreen(ScreenRequest request);

    ScreenResponse getScreenById(Long id);

    PageResponse<ScreenResponse> getAllScreens(
            int page, int size, String sortBy, String direction);

    ScreenResponse updateScreen(Long id, ScreenRequest request);

    void deleteScreen(Long id);

    PageResponse<ScreenResponse> getActiveScreens(
            int page, int size, String sortBy, String direction);

    PageResponse<ScreenResponse> getScreensByTheatre(
            Long theatreId, boolean activeOnly,
            int page, int size, String sortBy, String direction);

    PageResponse<ScreenResponse> getScreensByType(
            ScreenType screenType,
            int page, int size, String sortBy, String direction);

    ScreenResponse updateScreenStatus(Long id, boolean active);
}
