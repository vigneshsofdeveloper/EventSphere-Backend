
package com.eventsphere.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eventsphere.dto.TicketResponseDTO;
import com.eventsphere.entity.Booking;
import com.eventsphere.entity.Ticket;
import com.eventsphere.repository.TicketRepository;
import com.eventsphere.security.QrTokenEncryptionService;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final QrTokenEncryptionService qrTokenEncryptionService;

    private final SecureRandom secureRandom = new SecureRandom();

    public TicketService(
            TicketRepository ticketRepository,
            QrTokenEncryptionService qrTokenEncryptionService) {

        this.ticketRepository = ticketRepository;
        this.qrTokenEncryptionService = qrTokenEncryptionService;
    }

    // ==========================================
    // GENERATE TICKETS AFTER SUCCESSFUL PAYMENT
    // ==========================================

    @Transactional
    public List<TicketResponseDTO> generateTickets(Booking booking) {

        if (booking == null || booking.getId() == null) {
            throw new IllegalArgumentException(
                    "Valid booking is required");
        }

        if (!"CONFIRMED".equals(booking.getStatus())) {
            throw new IllegalStateException(
                    "Tickets can only be generated for confirmed bookings");
        }

        if (booking.getQuantity() == null || booking.getQuantity() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid ticket quantity");
        }

        if (ticketRepository.existsByBookingId(booking.getId())) {
            throw new IllegalStateException(
                    "Tickets already exist for this booking");
        }

        // Generate one QR token for the complete booking.
        String bookingQrToken = generateSecureToken();

        // Encrypt original token for future retrieval.
        String encryptedQrToken =
                qrTokenEncryptionService.encrypt(bookingQrToken);

        List<Ticket> tickets = new ArrayList<>();

        for (int i = 0; i < booking.getQuantity(); i++) {

            Ticket ticket = new Ticket();

            ticket.setBooking(booking);

            if (i == 0) {

                // First ticket stores the booking-level QR hash.
                ticket.setTokenHash(hashToken(bookingQrToken));

                // Save encrypted original QR token.
                ticket.setQrTokenEncrypted(encryptedQrToken);

            } else {

                // Other tickets receive unique internal hashes.
                ticket.setTokenHash(
                        hashToken(generateSecureToken()));
            }

            ticket.setStatus("ACTIVE");

            tickets.add(ticket);
        }

        List<Ticket> savedTickets =
                ticketRepository.saveAll(tickets);

        Ticket firstTicket = savedTickets.get(0);

        TicketResponseDTO response = new TicketResponseDTO(
                firstTicket.getId(),
                bookingQrToken,
                "ACTIVE"
        );

        List<TicketResponseDTO> responses = new ArrayList<>();

        responses.add(response);

        return responses;
    }

    // ==========================================
    // RETRIEVE OR RESTORE BOOKING QR TOKEN
    // ==========================================

    @Transactional
    public TicketResponseDTO getBookingQrToken(
            Long bookingId,
            String customerEmail) {

        if (bookingId == null ||
                customerEmail == null ||
                customerEmail.isBlank()) {

            throw new IllegalArgumentException(
                    "Valid booking ID and customer email are required");
        }

        // Verify booking ownership.
        List<Ticket> tickets =
                ticketRepository.findCustomerBookingTickets(
                        bookingId,
                        customerEmail
                );

        if (tickets.isEmpty()) {
            throw new IllegalArgumentException(
                    "Booking not found or access denied");
        }

        // First ticket contains the booking-level QR token.
        Ticket firstTicket = tickets.get(0);

        if (!"CONFIRMED".equals(
                firstTicket.getBooking().getStatus())) {

            throw new IllegalStateException(
                    "Tickets are available only for confirmed bookings");
        }

        String encryptedToken =
                firstTicket.getQrTokenEncrypted();

        String qrToken;

        // ------------------------------------------
        // CASE 1: RESTORE QR FOR AN OLDER BOOKING
        // ------------------------------------------

        if (encryptedToken == null || encryptedToken.isBlank()) {

            // Only restore if every ticket is still active.
            boolean allTicketsActive = tickets.stream()
                    .allMatch(ticket ->
                            "ACTIVE".equals(ticket.getStatus()));

            if (!allTicketsActive) {
                throw new IllegalStateException(
                        "Cannot restore QR token because tickets "
                                + "are not all active");
            }

            // Generate a new secure booking QR token.
            qrToken = generateSecureToken();

            // Update the first ticket's hash.
            firstTicket.setTokenHash(hashToken(qrToken));

            // Encrypt and persist the replacement token.
            String newEncryptedToken =
                    qrTokenEncryptionService.encrypt(qrToken);

            firstTicket.setQrTokenEncrypted(newEncryptedToken);

            ticketRepository.save(firstTicket);
        }

        // ------------------------------------------
        // CASE 2: RETRIEVE EXISTING QR TOKEN
        // ------------------------------------------

        else {

            // Decrypt the original saved token.
            qrToken =
                    qrTokenEncryptionService.decrypt(encryptedToken);
        }

        return new TicketResponseDTO(
                firstTicket.getId(),
                qrToken,
                firstTicket.getStatus()
        );
    }

    // ==========================================
    // GENERATE SECURE RANDOM TOKEN
    // ==========================================

    private String generateSecureToken() {

        byte[] tokenBytes = new byte[32];

        secureRandom.nextBytes(tokenBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(tokenBytes);
    }

    // ==========================================
    // SHA-256 TOKEN HASH
    // ==========================================

    private String hashToken(String token) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8));

            StringBuilder result = new StringBuilder();

            for (byte b : hash) {
                result.append(String.format("%02x", b));
            }

            return result.toString();

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                    "Unable to hash booking QR token", e);
        }
    }
}
