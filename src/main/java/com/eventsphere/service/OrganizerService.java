
package com.eventsphere.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.eventsphere.dto.BookingResponseDTO;
import com.eventsphere.entity.Event;
import com.eventsphere.repository.BookingRepository;
import com.eventsphere.repository.EventRepository;

@Service
public class OrganizerService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;

    public OrganizerService(
            BookingRepository bookingRepository,
            EventRepository eventRepository) {

        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
    }

    // 1. GET ALL BOOKINGS FOR ORGANIZER
    public List<BookingResponseDTO> getOrganizerBookings(String email) {

        return bookingRepository
                .findByEvent_Organizer_Email(email)
                .stream()
                .map(BookingResponseDTO::new)
                .toList();
    }

    // 2. GET BOOKINGS FOR A PARTICULAR EVENT
    public List<BookingResponseDTO> getEventBookings(
            Long eventId, String email) {

        Event event = getAuthorizedEvent(eventId, email);

        return bookingRepository.findByEventId(event.getId())
                .stream()
                .map(BookingResponseDTO::new)
                .toList();
    }

    // 3. GET TOTAL CONFIRMED TICKETS SOLD
    public Long getTotalTicketsSold(Long eventId, String email) {

        Event event = getAuthorizedEvent(eventId, email);

        return bookingRepository.getTotalConfirmedTickets(event.getId());
    }

    // 4. GET TOTAL CONFIRMED BOOKING REVENUE
    public BigDecimal getTotalRevenue(Long eventId, String email) {

        Event event = getAuthorizedEvent(eventId, email);

        return bookingRepository.getTotalConfirmedRevenue(event.getId());
    }

    // 5. CHECK EVENT OWNERSHIP
    private Event getAuthorizedEvent(Long eventId, String email) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Event not found with ID: " + eventId));

        if (event.getOrganizer() == null ||
                !event.getOrganizer().getEmail().equals(email)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to access this event");
        }

        return event;
    }
}
