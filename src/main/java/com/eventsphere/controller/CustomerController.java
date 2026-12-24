
package com.eventsphere.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.eventsphere.dto.CustomerProfileDTO;
import com.eventsphere.dto.TicketStatusResponseDTO;
import com.eventsphere.dto.TicketResponseDTO;

import com.eventsphere.entity.Event;
import com.eventsphere.entity.Ticket;

import com.eventsphere.service.CustomerService;
import com.eventsphere.service.EventService;
import com.eventsphere.service.TicketService;

import com.eventsphere.repository.TicketRepository;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    private final CustomerService customerService;
    private final EventService eventService;
    private final TicketRepository ticketRepository;
    private final TicketService ticketService;

    public CustomerController(
            CustomerService customerService,
            EventService eventService,
            TicketRepository ticketRepository,
            TicketService ticketService) {

        this.customerService = customerService;
        this.eventService = eventService;
        this.ticketRepository = ticketRepository;
        this.ticketService = ticketService;
    }

    // ==========================================
    // GET CUSTOMER PROFILE
    // ==========================================

    @GetMapping("/profile")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CustomerProfileDTO> getProfile(
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                customerService.getProfile(email)
        );
    }

    // ==========================================
    // UPDATE CUSTOMER PROFILE
    // ==========================================

    @PutMapping("/profile")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CustomerProfileDTO> updateProfile(
            @RequestBody CustomerProfileDTO request,
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                customerService.updateProfile(email, request)
        );
    }

    // ==========================================
    // GET ALL EVENTS FOR CUSTOMERS
    // ==========================================

    @GetMapping("/events")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public ResponseEntity<List<Event>> getCustomerEvents() {

        return ResponseEntity.ok(
                eventService.getAllEvents()
        );
    }

    // ==========================================
    // GET TICKET STATUS AND PERSISTENT QR TOKEN
    // ==========================================

    @GetMapping("/tickets/booking/{bookingId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<TicketStatusResponseDTO> getBookingTicketStatus(
            @PathVariable Long bookingId,
            Authentication authentication) {

        String customerEmail = authentication.getName();

        // Verify booking ownership.
        List<Ticket> tickets =
                ticketRepository.findCustomerBookingTickets(
                        bookingId,
                        customerEmail
                );

        if (tickets.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // Build ticket status information.
        List<TicketStatusResponseDTO.TicketInfo> ticketInfo =
                tickets.stream()
                        .map(ticket ->
                                new TicketStatusResponseDTO.TicketInfo(
                                        ticket.getId(),
                                        ticket.getStatus(),
                                        ticket.getUsedAt()
                                )
                        )
                        .collect(Collectors.toList());

        // Preserve existing response structure.
        TicketStatusResponseDTO response =
                new TicketStatusResponseDTO(
                        bookingId,
                        ticketInfo.size(),
                        ticketInfo
                );

        // Retrieve or restore QR token for confirmed bookings.
        Ticket firstTicket = tickets.get(0);

        if ("CONFIRMED".equals(
                firstTicket.getBooking().getStatus())) {

            try {

                TicketResponseDTO qrResponse =
                        ticketService.getBookingQrToken(
                                bookingId,
                                customerEmail
                        );

                response.setQrToken(
                        qrResponse.getQrToken()
                );

            } catch (IllegalStateException e) {

                // Keep ticket status available even when
                // a QR token cannot be issued or restored.
                System.err.println(
                        "QR token unavailable for booking "
                                + bookingId + ": " + e.getMessage()
                );
            }
        }

        return ResponseEntity.ok(response);
    }
}
