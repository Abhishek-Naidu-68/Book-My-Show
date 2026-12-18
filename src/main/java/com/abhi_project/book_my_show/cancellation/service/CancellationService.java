package com.abhi_project.book_my_show.cancellation.service;

import com.abhi_project.book_my_show.cancellation.dto.CancellationResponse;

public interface CancellationService {

    CancellationResponse cancelConfirmedBooking(
            String email,
            Long bookingId);

    CancellationResponse getCancellationDetails(
            String email,
            Long bookingId);
}