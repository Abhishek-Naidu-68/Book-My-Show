package com.abhi_project.book_my_show.ticket.controller;

import java.nio.charset.StandardCharsets;
import java.security.Principal;

import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.abhi_project.book_my_show.ticket.dto.TicketResponse;
import com.abhi_project.book_my_show.ticket.dto.TicketVerificationResponse;
import com.abhi_project.book_my_show.ticket.service.TicketService;
import com.abhi_project.book_my_show.ticket.util.TicketHtmlRenderer;

import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api")
public class TicketController {

    private final TicketService ticketService;

    private final TicketHtmlRenderer ticketHtmlRenderer;

    public TicketController(
            TicketService ticketService,
            TicketHtmlRenderer ticketHtmlRenderer) {

        this.ticketService = ticketService;
        this.ticketHtmlRenderer = ticketHtmlRenderer;
    }

    @GetMapping("/tickets/booking/{bookingId}")
    public ResponseEntity<TicketResponse> getTicket(
            Principal principal,
            @PathVariable @Positive Long bookingId) {

        TicketResponse ticket = ticketService.getTicket(
                principal.getName(),
                bookingId);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(ticket);
    }

    @GetMapping("/tickets/booking/{bookingId}/download")
    public ResponseEntity<byte[]> downloadTicket(
            Principal principal,
            @PathVariable @Positive Long bookingId) {

        TicketResponse ticket = ticketService.getTicket(
                principal.getName(),
                bookingId);

        String html = ticketHtmlRenderer.render(ticket);

        byte[] content =
                html.getBytes(StandardCharsets.UTF_8);

        String filename =
                "ticket-" + bookingId + ".html";

        String contentDisposition =
                ContentDisposition.attachment()
                    .filename(filename)
                    .build()
                    .toString();

        return ResponseEntity.ok()
                .contentType(
                    new MediaType(
                        "text",
                        "html",
                        StandardCharsets.UTF_8))
                .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    contentDisposition)
                .cacheControl(CacheControl.noStore())
                .contentLength(content.length)
                .body(content);
    }

    @GetMapping("/admin/tickets/verify/{bookingReference}")
    public ResponseEntity<TicketVerificationResponse>
            verifyTicket(
                    @PathVariable String bookingReference) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(ticketService.verifyTicket(
                        bookingReference));
    }
}