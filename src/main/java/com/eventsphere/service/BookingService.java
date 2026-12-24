
package com.eventsphere.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import jakarta.persistence.EntityManager;

import com.eventsphere.entity.Booking;
import com.eventsphere.entity.Event;
import com.eventsphere.entity.User;

import com.eventsphere.repository.BookingRepository;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.UserRepository;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final EntityManager entityManager;

    public BookingService(
            BookingRepository bookingRepository,
            EventRepository eventRepository,
            UserRepository userRepository,
            EntityManager entityManager) {

        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.entityManager = entityManager;
    }

    // ==========================================
    // CUSTOMER BOOKING MANAGEMENT
    // ==========================================

    // 1. CREATE BOOKING
    @Transactional
    public Booking createBooking(
            Long eventId, Integer quantity, String email) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Ticket quantity must be greater than zero");
        }

        User customer = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found"));

        boolean isCustomer = customer.getRoles().stream()
                .anyMatch(role ->
                        role.getName().equals("CUSTOMER"));

        if (!isCustomer) {
            throw new RuntimeException(
                    "Only customers can book tickets");
        }

        // Lock event to prevent simultaneous overbooking
        Event event = eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() ->
                        new RuntimeException("Event not found"));

        if (event.getCapacity() == null ||
                event.getCapacity() <= 0) {

            throw new RuntimeException(
                    "Event capacity is unavailable");
        }

        if (event.getTicketPrice() == null ||
                event.getTicketPrice().signum() < 0) {

            throw new RuntimeException(
                    "Invalid event ticket price");
        }

        // Count pending and confirmed reservations
        Long reservedTickets =
                bookingRepository.sumReservedTickets(eventId);

        if (reservedTickets == null) {
            reservedTickets = 0L;
        }

        long availableTickets =
                event.getCapacity() - reservedTickets;

        if (quantity > availableTickets) {
            throw new RuntimeException(
                    "Not enough tickets available. Remaining: "
                    + Math.max(availableTickets, 0));
        }

        BigDecimal totalAmount =
                event.getTicketPrice().multiply(
                        BigDecimal.valueOf(quantity));

        Booking booking = new Booking();

        booking.setCustomer(customer);
        booking.setEvent(event);
        booking.setQuantity(quantity);
        booking.setTotalAmount(totalAmount);

        // Booking waits for payment
        booking.setStatus("PENDING");

        return bookingRepository.save(booking);
    }

    // 2. GET CUSTOMER BOOKINGS
    @Transactional(readOnly = true)
    public List<Booking> getCustomerBookings(String email) {

        return bookingRepository.findByCustomerEmail(email);
    }

    // 3. GET BOOKING BY ID
    @Transactional(readOnly = true)
    public Booking getBookingById(
            Long bookingId, String email) {

        return bookingRepository.findByIdAndCustomerEmail(
                bookingId, email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Booking not found"));
    }

    // 4. CANCEL CUSTOMER BOOKING
    @Transactional
    public Booking cancelBooking(
            Long bookingId, String email) {

        Booking booking = getBookingById(bookingId, email);

        Long eventId = booking.getEvent().getId();

        // Lock event before changing booking status
        eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() ->
                        new RuntimeException("Event not found"));

        // Refresh booking to get latest database status
        entityManager.refresh(booking);

        if ("CANCELLED".equals(booking.getStatus())) {
            throw new RuntimeException(
                    "Booking is already cancelled");
        }

        booking.setStatus("CANCELLED");

        return bookingRepository.save(booking);
    }

    // ==========================================
    // ADMIN BOOKING MANAGEMENT
    // ==========================================

    // 5. GET ALL BOOKINGS - ADMIN
    @Transactional(readOnly = true)
    public List<Booking> getAllBookings() {

        return bookingRepository.findAll();
    }

    // ==========================================
    // ORGANIZER BOOKING MANAGEMENT
    // ==========================================

    // 6. GET BOOKINGS FOR ORGANIZER'S OWN EVENTS
    @Transactional(readOnly = true)
    public List<Booking> getOrganizerBookings(String organizerEmail) {

        User organizer = userRepository.findByEmail(organizerEmail)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Organizer not found"));

        boolean isOrganizer = organizer.getRoles().stream()
                .anyMatch(role ->
                        role.getName().equals("ORGANIZER"));

        if (!isOrganizer) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only organizers can access event bookings");
        }

        // Fetch bookings belonging only to this organizer's events
        return bookingRepository
                .findByEvent_Organizer_Email(organizerEmail);
    }
}
