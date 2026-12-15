
package com.abhi_project.book_my_show.seat.service;

import java.util.List;

import com.abhi_project.book_my_show.common.dto.PageResponse;
import com.abhi_project.book_my_show.seat.dto.BulkSeatRequest;
import com.abhi_project.book_my_show.seat.dto.BulkSeatResponse;
import com.abhi_project.book_my_show.seat.dto.ScreenCapacityResponse;
import com.abhi_project.book_my_show.seat.dto.SeatRequest;
import com.abhi_project.book_my_show.seat.dto.SeatResponse;
import com.abhi_project.book_my_show.seat.dto.SeatUpdateRequest;
import com.abhi_project.book_my_show.seat.enums.SeatType;

public interface SeatService {

    SeatResponse createSeat(SeatRequest request);

    SeatResponse getSeatById(Long id);

    PageResponse<SeatResponse> getAllSeats(
            int page,
            int size,
            String sortBy,
            String direction);

    SeatResponse updateSeat(
            Long id,
            SeatUpdateRequest request);

    void deleteSeat(Long id);

    SeatResponse updateSeatStatus(
            Long id,
            boolean active);

    BulkSeatResponse generateSeats(
            BulkSeatRequest request);

    List<SeatResponse> getSeatsByScreen(
            Long screenId,
            boolean activeOnly);

    List<SeatResponse> getSeatsByType(
            Long screenId,
            SeatType seatType);

    ScreenCapacityResponse getScreenCapacity(
            Long screenId);
}
