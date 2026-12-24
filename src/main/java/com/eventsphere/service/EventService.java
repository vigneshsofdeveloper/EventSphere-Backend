
package com.eventsphere.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.access.AccessDeniedException;

import com.eventsphere.entity.Event;
import com.eventsphere.entity.User;
import com.eventsphere.entity.Category;

import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.BookingRepository;
import com.eventsphere.repository.CategoryRepository;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;
    private final CategoryRepository categoryRepository;

    public EventService(
            EventRepository eventRepository,
            BookingRepository bookingRepository,
            CategoryRepository categoryRepository) {

        this.eventRepository = eventRepository;
        this.bookingRepository = bookingRepository;
        this.categoryRepository = categoryRepository;
    }

    // AUTOMATIC CATEGORY IMAGE MAPPING
    private String getCategoryImage(String categoryName) {

        if (categoryName == null) {
            return "https://images.unsplash.com/photo-1492684223066-81342ee5ff30?w=1200";
        }

        switch (categoryName.trim().toLowerCase(Locale.ROOT)) {

            case "food":
                return "https://images.unsplash.com/photo-1555939594-58d7cb561ad1?w=1200";

            case "cricket":
                return "https://images.unsplash.com/photo-1531415074968-036ba1b575da?w=1200";

            case "football":
                return "https://images.unsplash.com/photo-1522778119026-d647f0596c20?w=1200";

            case "basketball":
                return "https://images.unsplash.com/photo-1546519638-68e109498ffc?w=1200";

            case "badminton":
                return "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?w=1200";

            case "tennis":
                return "https://images.unsplash.com/photo-1622279457486-62dcc4a431d6?w=1200";

            case "volleyball":
                return "https://images.unsplash.com/photo-1612872087720-bb876e2e67d1?w=1200";

            case "athletics":
                return "https://images.unsplash.com/photo-1533561052604-c3beb6d55b8d?w=1200";

            case "esports":
                return "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=1200";

            case "music":
                return "https://images.unsplash.com/photo-1501386761578-eac5c94b800a?w=1200";

            case "business":
                return "https://images.unsplash.com/photo-1511795409834-ef04bbd61622?w=1200";

            case "education":
                return "https://images.unsplash.com/photo-1523580494863-6f3031224c94?w=1200";

            case "art":
                return "https://images.unsplash.com/photo-1579783902614-a3fb3927b6a5?w=1200";

            case "travel":
                return "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=1200";

            case "software development":
            case "advanced software development":
            case "technology":
                return "https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=1200";

            default:
                return "https://images.unsplash.com/photo-1492684223066-81342ee5ff30?w=1200";
        }
    }

    // ASSIGN EVENT IMAGE
    private void assignEventImage(Event event, String customImageUrl) {

        if (customImageUrl != null && !customImageUrl.isBlank()) {

            // Custom image takes priority
            event.setImageUrl(customImageUrl.trim());

        } else if (event.getCategory() != null) {

            // Automatically assign category image
            event.setImageUrl(
                    getCategoryImage(event.getCategory().getName())
            );

        } else {

            // Generic fallback image
            event.setImageUrl(getCategoryImage(null));
        }
    }

    // CREATE EVENT
    public Event createEvent(Event event, User organizer) {

        event.setOrganizer(organizer);

        // Validate and assign category
        if (event.getCategory() != null
                && event.getCategory().getId() != null) {

            Category category = categoryRepository.findById(
                    event.getCategory().getId())
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Category not found"));

            event.setCategory(category);

        } else {

            event.setCategory(null);
        }

        // Automatically assign category image or custom image
        assignEventImage(event, event.getImageUrl());

        return eventRepository.save(event);
    }

    // GET ALL EVENTS
    public List<Event> getAllEvents() {

        return eventRepository.findAll();
    }

    // GET EVENT BY ID
    public Event getEventById(Long id) {

        return eventRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Event not found with ID: " + id));
    }

    // GET EVENTS BY ORGANIZER
    public List<Event> getEventsByOrganizer(User organizer) {

        return eventRepository.findByOrganizer(organizer);
    }

    // SEARCH EVENTS BY TITLE
    public List<Event> searchEvents(String title) {

        return eventRepository.findByTitleContainingIgnoreCase(title);
    }

    // GET EVENTS BY CATEGORY
    public List<Event> getEventsByCategory(Long categoryId) {

        if (!categoryRepository.existsById(categoryId)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Category not found");
        }

        return eventRepository.findByCategory_Id(categoryId);
    }

    // CHECK EVENT OWNERSHIP
    private void checkEventOwnership(
            Event event,
            String userEmail,
            boolean isAdmin) {

        if (isAdmin) {
            return;
        }

        if (event.getOrganizer() == null
                || !event.getOrganizer().getEmail()
                        .equalsIgnoreCase(userEmail)) {

            throw new AccessDeniedException(
                    "You are not allowed to manage this event");
        }
    }

    // UPDATE EVENT
    @Transactional
    public Event updateEvent(
            Long id,
            Event updatedEvent,
            String userEmail,
            boolean isAdmin) {

        Event existingEvent = getEventById(id);

        // Check ownership
        checkEventOwnership(existingEvent, userEmail, isAdmin);

        // Validate capacity
        if (updatedEvent.getCapacity() == null
                || updatedEvent.getCapacity() < 0) {

            throw new IllegalArgumentException(
                    "Event capacity must be zero or greater");
        }

        // Prevent capacity from being reduced below reserved tickets
        Long reservedTickets =
                bookingRepository.sumReservedTickets(id);

        if (reservedTickets != null
                && updatedEvent.getCapacity() < reservedTickets) {

            throw new IllegalArgumentException(
                    "Capacity cannot be less than reserved tickets: "
                            + reservedTickets);
        }

        existingEvent.setTitle(updatedEvent.getTitle());
        existingEvent.setDescription(updatedEvent.getDescription());
        existingEvent.setVenue(updatedEvent.getVenue());
        existingEvent.setStartDateTime(updatedEvent.getStartDateTime());
        existingEvent.setEndDateTime(updatedEvent.getEndDateTime());
        existingEvent.setCapacity(updatedEvent.getCapacity());
        existingEvent.setTicketPrice(updatedEvent.getTicketPrice());

        // Update category
        if (updatedEvent.getCategory() != null
                && updatedEvent.getCategory().getId() != null) {

            Category category = categoryRepository.findById(
                    updatedEvent.getCategory().getId())
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Category not found"));

            existingEvent.setCategory(category);
        }

        // Assign image according to updated category
        assignEventImage(
                existingEvent,
                updatedEvent.getImageUrl()
        );

        return eventRepository.save(existingEvent);
    }

    // DELETE EVENT
    @Transactional
    public void deleteEvent(
            Long id,
            String userEmail,
            boolean isAdmin) {

        Event event = getEventById(id);

        checkEventOwnership(event, userEmail, isAdmin);

        // Protect existing booking records
        if (bookingRepository.existsByEvent_Id(id)) {

            throw new IllegalStateException(
                    "Cannot delete this event because booking records exist");
        }

        eventRepository.delete(event);
    }

    // GET AVAILABLE TICKETS
    public long getAvailableTickets(Long eventId) {

        Event event = getEventById(eventId);

        Long reservedTickets =
                bookingRepository.sumReservedTickets(eventId);

        if (reservedTickets == null) {
            reservedTickets = 0L;
        }

        return Math.max(
                event.getCapacity() - reservedTickets, 0);
    }
}
