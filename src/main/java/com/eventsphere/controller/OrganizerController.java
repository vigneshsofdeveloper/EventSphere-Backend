
package com.eventsphere.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.eventsphere.dto.BookingResponseDTO;
import com.eventsphere.dto.OrganizerDashboardDTO;
import com.eventsphere.service.OrganizerService;
import com.eventsphere.service.OrganizerDashboardService;

@RestController
@RequestMapping("/api/organizer")
@PreAuthorize("hasAnyRole('ADMIN', 'ORGANIZER')")
public class OrganizerController {

    private final OrganizerService organizerService;
    private final OrganizerDashboardService organizerDashboardService;

    public OrganizerController(
            OrganizerService organizerService,
            OrganizerDashboardService organizerDashboardService) {

        this.organizerService = organizerService;
        this.organizerDashboardService = organizerDashboardService;
    }

    // Get all bookings for the organizer
    @GetMapping("/bookings")
    public ResponseEntity<List<BookingResponseDTO>> getOrganizerBookings(
            Authentication authentication) {

        return ResponseEntity.ok(
                organizerService.getOrganizerBookings(authentication.getName())
        );
    }

    // Get bookings for a specific event
    @GetMapping("/events/{eventId}/bookings")
    public ResponseEntity<List<BookingResponseDTO>> getEventBookings(
            @PathVariable Long eventId,
            Authentication authentication) {

        return ResponseEntity.ok(
                organizerService.getEventBookings(
                        eventId, authentication.getName())
        );
    }

    // Get total tickets sold for an event
    @GetMapping("/events/{eventId}/tickets-sold")
    public ResponseEntity<Map<String, Object>> getTotalTicketsSold(
            @PathVariable Long eventId,
            Authentication authentication) {

        Long ticketsSold = organizerService.getTotalTicketsSold(
                eventId, authentication.getName());

        return ResponseEntity.ok(
                Map.of("eventId", eventId,
                       "totalTicketsSold", ticketsSold)
        );
    }

    // Get total revenue for an event
    @GetMapping("/events/{eventId}/revenue")
    public ResponseEntity<Map<String, Object>> getTotalRevenue(
            @PathVariable Long eventId,
            Authentication authentication) {

        BigDecimal revenue = organizerService.getTotalRevenue(
                eventId, authentication.getName());

        return ResponseEntity.ok(
                Map.of("eventId", eventId,
                       "totalRevenue", revenue)
        );
    }

    // Get organizer dashboard statistics
    @GetMapping("/dashboard")
    public ResponseEntity<OrganizerDashboardDTO> getDashboard(
            Authentication authentication) {

        return ResponseEntity.ok(
                organizerDashboardService.getDashboard(
                        authentication.getName())
        );
    }
}
