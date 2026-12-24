
package com.eventsphere.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.eventsphere.dto.EventResponseDTO;
import com.eventsphere.entity.Event;
import com.eventsphere.entity.Role;
import com.eventsphere.entity.User;
import com.eventsphere.repository.UserRepository;
import com.eventsphere.service.EventService;

@ExtendWith(MockitoExtension.class)
class EventControllerTest {

    @Mock
    private EventService eventService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private EventController eventController;

    private Event event;
    private User organizer;
    private Authentication authentication;

    private final String email = "organizer@example.com";

    @BeforeEach
    void setUp() {

        organizer = new User();
        organizer.setFullName("Test Organizer");
        organizer.setEmail(email);
        organizer.setRoles(Set.of(new Role("ORGANIZER")));

        authentication =
                new UsernamePasswordAuthenticationToken(
                        email,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_ORGANIZER"))
                );

        event = new Event();
        event.setId(10L);
        event.setTitle("Java Conference");
        event.setDescription("Java technology event");
        event.setVenue("Bangalore");
        event.setCapacity(100);
        event.setBookedTickets(20);
        event.setTicketPrice(new BigDecimal("500.00"));
        event.setOrganizer(organizer);
    }

    // 1. CREATE EVENT
    @Test
    void createEvent_success() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(organizer));

        when(eventService.createEvent(event, organizer))
                .thenReturn(event);

        ResponseEntity<EventResponseDTO> response =
                eventController.createEvent(event, authentication);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        assertEquals("Java Conference",
                response.getBody().getTitle());
        assertEquals(email,
                response.getBody().getOrganizerEmail());

        verify(eventService).createEvent(event, organizer);
    }

    // 2. GET ALL EVENTS
    @Test
    void getAllEvents_success() {

        when(eventService.getAllEvents())
                .thenReturn(List.of(event));

        ResponseEntity<List<EventResponseDTO>> response =
                eventController.getAllEvents();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("Java Conference",
                response.getBody().get(0).getTitle());

        verify(eventService).getAllEvents();
    }

    // 3. GET EVENT BY ID
    @Test
    void getEventById_success() {

        when(eventService.getEventById(10L))
                .thenReturn(event);

        ResponseEntity<EventResponseDTO> response =
                eventController.getEventById(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        assertEquals("Java Conference",
                response.getBody().getTitle());

        verify(eventService).getEventById(10L);
    }

    // 4. GET TICKET AVAILABILITY
    @Test
    void getTicketAvailability_success() {

        when(eventService.getAvailableTickets(10L))
                .thenReturn(80L);

        ResponseEntity<java.util.Map<String, Object>> response =
                eventController.getTicketAvailability(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(10L, response.getBody().get("eventId"));
        assertEquals(80L, response.getBody().get("availableTickets"));

        verify(eventService).getAvailableTickets(10L);
    }

    // 5. SEARCH EVENTS
    @Test
    void searchEvents_success() {

        when(eventService.searchEvents("Java"))
                .thenReturn(List.of(event));

        ResponseEntity<List<EventResponseDTO>> response =
                eventController.searchEvents("Java");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        assertEquals("Java Conference",
                response.getBody().get(0).getTitle());

        verify(eventService).searchEvents("Java");
    }

    // 6. GET EVENTS BY CATEGORY
    @Test
    void getEventsByCategory_success() {

        when(eventService.getEventsByCategory(2L))
                .thenReturn(List.of(event));

        ResponseEntity<List<EventResponseDTO>> response =
                eventController.getEventsByCategory(2L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        assertEquals("Java Conference",
                response.getBody().get(0).getTitle());

        verify(eventService).getEventsByCategory(2L);
    }

    // 7. UPDATE EVENT
    @Test
    void updateEvent_success() {

        Event updatedEvent = new Event();
        updatedEvent.setTitle("Updated Java Conference");

        Event savedEvent = new Event();
        savedEvent.setId(10L);
        savedEvent.setTitle("Updated Java Conference");

        when(eventService.updateEvent(
                10L,
                updatedEvent,
                email,
                false
        )).thenReturn(savedEvent);

        ResponseEntity<EventResponseDTO> response =
                eventController.updateEvent(
                        10L,
                        updatedEvent,
                        authentication
                );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Updated Java Conference",
                response.getBody().getTitle());

        verify(eventService).updateEvent(
                10L,
                updatedEvent,
                email,
                false
        );
    }

    // 8. DELETE EVENT
    @Test
    void deleteEvent_success() {

        doNothing().when(eventService)
                .deleteEvent(10L, email, false);

        ResponseEntity<String> response =
                eventController.deleteEvent(10L, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Event deleted successfully",
                response.getBody());

        verify(eventService).deleteEvent(10L, email, false);
    }
}