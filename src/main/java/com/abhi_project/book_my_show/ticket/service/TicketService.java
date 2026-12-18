package com.abhi_project.book_my_show.ticket.service;

import com.abhi_project.book_my_show.ticket.dto.TicketResponse;
import com.abhi_project.book_my_show.ticket.dto.TicketVerificationResponse;

public interface TicketService {

    TicketResponse getTicket(
            String email,
            Long bookingId);

    TicketVerificationResponse verifyTicket(
            String bookingReference);
}