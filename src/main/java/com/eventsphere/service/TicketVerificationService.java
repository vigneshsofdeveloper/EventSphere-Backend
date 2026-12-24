
package com.eventsphere.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.eventsphere.dto.TicketScanResponseDTO;
import com.eventsphere.entity.Ticket;
import com.eventsphere.entity.User;
import com.eventsphere.repository.TicketRepository;
import com.eventsphere.repository.UserRepository;

@Service
public class TicketVerificationService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public TicketVerificationService(
            TicketRepository ticketRepository,
            UserRepository userRepository) {

        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public TicketScanResponseDTO verifyTicket(
            String qrToken,
            Long eventId,
            String authenticatedEmail,
            boolean isAdmin) {

        // 1. Validate QR token
        if (qrToken == null || qrToken.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "QR token is required");
        }

        // 2. Validate selected event ID
        if (eventId == null || eventId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Valid event ID is required");
        }

        // 3. Find authenticated scanner
        User scanner = userRepository.findByEmail(authenticatedEmail)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Scanner user not found"));

        // 4. Hash QR token
        String tokenHash = hashToken(qrToken);

        // 5. Find and lock ticket
        Ticket ticket = ticketRepository
                .findByTokenHashForUpdate(tokenHash)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Invalid booking QR code"));

        // 6. Get actual event information
        Long actualEventId = ticket.getBooking()
                .getEvent()
                .getId();

        // 7. Verify QR belongs to selected event
        if (!Objects.equals(actualEventId, eventId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This QR code does not belong to the selected event");
        }

        // 8. Check organizer authorization
        String organizerEmail = ticket.getBooking()
                .getEvent()
                .getOrganizer()
                .getEmail();

        if (!isAdmin &&
                !organizerEmail.equalsIgnoreCase(authenticatedEmail)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to scan this event's tickets");
        }

        // 9. Verify booking status
        if (!"CONFIRMED".equals(ticket.getBooking().getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Booking is not confirmed");
        }

        // 10. Check whether the event has ended
        LocalDateTime eventEndDateTime = ticket.getBooking()
                .getEvent()
                .getEndDateTime();

        if (eventEndDateTime != null &&
                !LocalDateTime.now().isBefore(eventEndDateTime)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Event has ended. This booking QR code is no longer valid.");
        }

        // 11. Get every ticket belonging to this booking
        Long bookingId = ticket.getBooking().getId();

        List<Ticket> bookingTickets =
                ticketRepository.findByBookingId(bookingId);

        if (bookingTickets == null || bookingTickets.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No tickets found for this booking");
        }

        // 12. Check all tickets before changing any ticket
        for (Ticket bookingTicket : bookingTickets) {

            if (!"ACTIVE".equals(bookingTicket.getStatus())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Booking tickets have already been used or cancelled");
            }
        }

        // 13. Mark all tickets as USED
        LocalDateTime checkInTime = LocalDateTime.now();

        for (Ticket bookingTicket : bookingTickets) {

            bookingTicket.setStatus("USED");
            bookingTicket.setUsedAt(checkInTime);
            bookingTicket.setCheckedInBy(scanner);
        }

        // 14. Save all tickets
        ticketRepository.saveAll(bookingTickets);

        // 15. Return successful response
        int totalTickets = bookingTickets.size();

        return new TicketScanResponseDTO(
                true,
                "All " + totalTickets + " tickets checked in successfully",
                ticket.getId(),
                "USED",
                ticket.getBooking().getEvent().getTitle()
        );
    }

    private String hashToken(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                    "Unable to verify ticket token", e);
        }
    }
}
