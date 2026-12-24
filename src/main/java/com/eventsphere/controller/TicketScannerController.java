
package com.eventsphere.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.eventsphere.dto.TicketScanRequestDTO;
import com.eventsphere.dto.TicketScanResponseDTO;
import com.eventsphere.service.TicketVerificationService;

@RestController
@RequestMapping("/api/organizer/tickets")
public class TicketScannerController {

    private final TicketVerificationService ticketVerificationService;

    public TicketScannerController(
            TicketVerificationService ticketVerificationService) {
        this.ticketVerificationService = ticketVerificationService;
    }

    @PostMapping("/scan")
    public ResponseEntity<TicketScanResponseDTO> scanTicket(
            @RequestBody TicketScanRequestDTO request,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        "ROLE_ADMIN".equals(authority.getAuthority()));

        TicketScanResponseDTO response =
                ticketVerificationService.verifyTicket(
                        request.getQrToken(),
                        request.getEventId(),
                        authentication.getName(),
                        isAdmin
                );

        return ResponseEntity.ok(response);
    }
}
