
package com.eventsphere.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.eventsphere.dto.EventResponseDTO;
import com.eventsphere.entity.Event;
import com.eventsphere.entity.User;
import com.eventsphere.repository.UserRepository;
import com.eventsphere.service.EventService;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;
    private final UserRepository userRepository;

    public EventController(
            EventService eventService,
            UserRepository userRepository) {

        this.eventService = eventService;
        this.userRepository = userRepository;
    }

    // CHECK WHETHER CURRENT USER IS ADMIN
    private boolean isAdmin(Authentication authentication) {

        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
    }

    // 1. CREATE EVENT
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ORGANIZER')")
    public ResponseEntity<EventResponseDTO> createEvent(
            @RequestBody Event event,
            Authentication authentication) {

        String email = authentication.getName();

        User organizer = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Event savedEvent =
                eventService.createEvent(event, organizer);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new EventResponseDTO(savedEvent));
    }

    // 2. GET ALL EVENTS
    @GetMapping
    public ResponseEntity<List<EventResponseDTO>> getAllEvents() {

        List<EventResponseDTO> events = eventService.getAllEvents()
                .stream()
                .map(EventResponseDTO::new)
                .toList();

        return ResponseEntity.ok(events);
    }

    // 3. GET EVENT BY ID
    @GetMapping("/{id}")
    public ResponseEntity<EventResponseDTO> getEventById(
            @PathVariable Long id) {

        Event event = eventService.getEventById(id);

        return ResponseEntity.ok(new EventResponseDTO(event));
    }

    // 4. GET TICKET AVAILABILITY
    @GetMapping("/{id}/availability")
    public ResponseEntity<Map<String, Object>> getTicketAvailability(
            @PathVariable Long id) {

        long availableTickets =
                eventService.getAvailableTickets(id);

        return ResponseEntity.ok(
                Map.of(
                        "eventId", id,
                        "availableTickets", availableTickets
                )
        );
    }

    // 5. SEARCH EVENTS BY TITLE
    @GetMapping("/search")
    public ResponseEntity<List<EventResponseDTO>> searchEvents(
            @RequestParam String title) {

        List<EventResponseDTO> events =
                eventService.searchEvents(title)
                        .stream()
                        .map(EventResponseDTO::new)
                        .toList();

        return ResponseEntity.ok(events);
    }

    // 6. GET EVENTS BY CATEGORY
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<EventResponseDTO>> getEventsByCategory(
            @PathVariable Long categoryId) {

        List<EventResponseDTO> events =
                eventService.getEventsByCategory(categoryId)
                        .stream()
                        .map(EventResponseDTO::new)
                        .toList();

        return ResponseEntity.ok(events);
    }

    // 7. UPDATE EVENT
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ORGANIZER')")
    public ResponseEntity<EventResponseDTO> updateEvent(
            @PathVariable Long id,
            @RequestBody Event updatedEvent,
            Authentication authentication) {

        Event event = eventService.updateEvent(
                id,
                updatedEvent,
                authentication.getName(),
                isAdmin(authentication)
        );

        return ResponseEntity.ok(new EventResponseDTO(event));
    }

    // 8. DELETE EVENT
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ORGANIZER')")
    public ResponseEntity<String> deleteEvent(
            @PathVariable Long id,
            Authentication authentication) {

        eventService.deleteEvent(
                id,
                authentication.getName(),
                isAdmin(authentication)
        );

        return ResponseEntity.ok(
                "Event deleted successfully"
        );
    }
}
