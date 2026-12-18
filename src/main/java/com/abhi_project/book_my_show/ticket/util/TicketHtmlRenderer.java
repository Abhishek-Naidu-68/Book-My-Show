package com.abhi_project.book_my_show.ticket.util;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

import com.abhi_project.book_my_show.ticket.dto.TicketResponse;

@Component
public class TicketHtmlRenderer {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter
                .ofPattern(
                    "dd MMM uuuu, hh:mm a z",
                    Locale.ENGLISH)
                .withZone(ZoneId.of("Asia/Kolkata"));

    public String render(TicketResponse ticket) {

        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport"
                      content="width=device-width, initial-scale=1">
                <title>Cinema E-Ticket</title>

                <style>

                    body {
                        font-family: Arial, sans-serif;
                        background: #f1f5f9;
                        color: #0f172a;
                        margin: 0;
                        padding: 30px 15px;
                    }

                    .ticket {
                        max-width: 620px;
                        margin: auto;
                        background: white;
                        border: 1px solid #cbd5e1;
                        border-radius: 12px;
                        overflow: hidden;
                    }

                    .header {
                        background: #172554;
                        color: white;
                        padding: 24px;
                    }

                    .content {
                        padding: 24px;
                    }

                    .details {
                        padding: 12px 0;
                        border-bottom: 1px solid #e2e8f0;
                    }

                    .label {
                        font-size: 12px;
                        color: #64748b;
                        margin-bottom: 5px;
                    }

                    .value {
                        font-size: 16px;
                        font-weight: bold;
                        overflow-wrap: anywhere;
                    }

                    .amount {
                        font-size: 28px;
                        color: #166534;
                        font-weight: bold;
                    }

                    .footer {
                        background: #f8fafc;
                        padding: 20px;
                        text-align: center;
                        font-size: 12px;
                        color: #475569;
                    }

                    @media print {
                        body {
                            background: white;
                            padding: 0;
                        }
                    }

                </style>
            </head>

            <body>

                <div class="ticket">

                    <div class="header">
                        <div>CINEMA BOOKING</div>
                        <h1>E-Ticket</h1>
                    </div>

                    <div class="content">

                        <h2>%s</h2>

                        <div class="details">
                            <div class="label">Theatre</div>
                            <div class="value">%s</div>
                        </div>

                        <div class="details">
                            <div class="label">City and Screen</div>
                            <div class="value">%s | %s</div>
                        </div>

                        <div class="details">
                            <div class="label">Show Time</div>
                            <div class="value">%s</div>
                        </div>

                        <div class="details">
                            <div class="label">Reserved Seats</div>
                            <div class="value">%s</div>
                        </div>

                        <div class="details">
                            <div class="label">Number of Tickets</div>
                            <div class="value">%d</div>
                        </div>

                        <div class="details">
                            <div class="label">Amount Paid</div>
                            <div class="amount">%s %s</div>
                        </div>

                        <div class="details">
                            <div class="label">Booking Reference</div>
                            <div class="value">%s</div>
                        </div>

                        <div class="details">
                            <div class="label">Payment Reference</div>
                            <div class="value">%s</div>
                        </div>

                        <div class="details">
                            <div class="label">Issued At</div>
                            <div class="value">%s</div>
                        </div>

                    </div>

                    <div class="footer">
                        Present your booking reference for verification.
                        Cancelled or refunded tickets are invalid.
                        <p>Development application - simulated payment.</p>
                    </div>

                </div>

            </body>
            </html>
            """.formatted(

                escape(ticket.movieTitle()),

                escape(ticket.theatreName()),

                escape(ticket.cityName()),

                escape(ticket.screenName()),

                escape(DATE_FORMAT.format(
                        ticket.showStartTime())),

                escape(String.join(", ", ticket.seats())),

                ticket.totalSeats(),

                escape(ticket.currency()),

                escape(ticket.totalAmount().toPlainString()),

                escape(ticket.bookingReference()),

                escape(ticket.paymentReference()),

                escape(DATE_FORMAT.format(ticket.issuedAt()))
        );
    }

    private String escape(String value) {

        return HtmlUtils.htmlEscape(
                value == null ? "" : value);
    }
}