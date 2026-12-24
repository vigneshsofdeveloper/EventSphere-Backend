
package com.eventsphere.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.eventsphere.entity.Booking;
import com.eventsphere.entity.Event;
import com.eventsphere.entity.Role;
import com.eventsphere.entity.User;
import com.eventsphere.repository.BookingRepository;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private BookingService bookingService;

    private User createCustomer(String email) {
        User customer = new User();
        customer.setEmail(email);
        customer.setRoles(Set.of(new Role("CUSTOMER")));
        return customer;
    }

    private void prepareCustomerAndEvent(
            String email, Long eventId, Event event) {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(createCustomer(email)));

        when(eventRepository.findByIdForUpdate(eventId))
                .thenReturn(Optional.of(event));
    }

    // TEST 1: Successful booking
    @Test
    void createBooking_successfulBooking() {

        String email = "customer@example.com";
        Long eventId = 1L;

        Event event = mock(Event.class);

        when(event.getCapacity()).thenReturn(100);
        when(event.getTicketPrice()).thenReturn(new BigDecimal("899"));

        prepareCustomerAndEvent(email, eventId, event);

        when(bookingRepository.sumReservedTickets(eventId)).thenReturn(0L);

        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Booking result = bookingService.createBooking(eventId, 2, email);

        assertNotNull(result);
        assertEquals(2, result.getQuantity());
        assertEquals(new BigDecimal("1798"), result.getTotalAmount());
        assertEquals("PENDING", result.getStatus());

        verify(bookingRepository).save(any(Booking.class));
    }

    // TEST 2: Invalid quantity
    @Test
    void createBooking_invalidQuantity_throwsException() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.createBooking(
                        1L, 0, "customer@example.com"));

        assertEquals("Ticket quantity must be greater than zero",
                exception.getMessage());

        verifyNoInteractions(
                userRepository, eventRepository, bookingRepository);
    }

    // TEST 3: Insufficient tickets
    @Test
    void createBooking_insufficientTickets_throwsException() {

        String email = "customer@example.com";
        Long eventId = 1L;

        Event event = mock(Event.class);
        when(event.getCapacity()).thenReturn(5);
        when(event.getTicketPrice()).thenReturn(new BigDecimal("899"));

        prepareCustomerAndEvent(email, eventId, event);

        when(bookingRepository.sumReservedTickets(eventId)).thenReturn(4L);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> bookingService.createBooking(eventId, 2, email));

        assertEquals("Not enough tickets available. Remaining: 1",
                exception.getMessage());

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    // TEST 4: Customer not found
    @Test
    void createBooking_customerNotFound_throwsException() {

        String email = "unknown@example.com";

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> bookingService.createBooking(1L, 2, email));

        assertEquals("Customer not found", exception.getMessage());

        verifyNoInteractions(eventRepository, bookingRepository);
    }

    // TEST 5: Non-customer cannot book
    @Test
    void createBooking_nonCustomer_throwsException() {

        String email = "organizer@example.com";

        User organizer = new User();
        organizer.setEmail(email);
        organizer.setRoles(Set.of(new Role("ORGANIZER")));

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(organizer));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> bookingService.createBooking(1L, 2, email));

        assertEquals("Only customers can book tickets", exception.getMessage());

        verifyNoInteractions(eventRepository, bookingRepository);
    }

    // TEST 6: Event not found
    @Test
    void createBooking_eventNotFound_throwsException() {

        String email = "customer@example.com";
        Long eventId = 1L;

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(createCustomer(email)));

        when(eventRepository.findByIdForUpdate(eventId))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> bookingService.createBooking(eventId, 2, email));

        assertEquals("Event not found", exception.getMessage());

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    // TEST 7: Zero capacity
    @Test
    void createBooking_zeroCapacity_throwsException() {

        String email = "customer@example.com";
        Long eventId = 1L;

        Event event = mock(Event.class);
        when(event.getCapacity()).thenReturn(0);

        prepareCustomerAndEvent(email, eventId, event);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> bookingService.createBooking(eventId, 2, email));

        assertEquals("Event capacity is unavailable", exception.getMessage());
    }

    // TEST 8: Negative capacity
    @Test
    void createBooking_negativeCapacity_throwsException() {

        String email = "customer@example.com";
        Long eventId = 1L;

        Event event = mock(Event.class);
        when(event.getCapacity()).thenReturn(-5);

        prepareCustomerAndEvent(email, eventId, event);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> bookingService.createBooking(eventId, 2, email));

        assertEquals("Event capacity is unavailable", exception.getMessage());
    }

    // TEST 9: Negative ticket price
    @Test
    void createBooking_negativeTicketPrice_throwsException() {

        String email = "customer@example.com";
        Long eventId = 1L;

        Event event = mock(Event.class);
        when(event.getCapacity()).thenReturn(100);
        when(event.getTicketPrice()).thenReturn(new BigDecimal("-100"));

        prepareCustomerAndEvent(email, eventId, event);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> bookingService.createBooking(eventId, 2, email));

        assertEquals("Invalid event ticket price", exception.getMessage());
    }

    // TEST 10: Null ticket price
    @Test
    void createBooking_nullTicketPrice_throwsException() {

        String email = "customer@example.com";
        Long eventId = 1L;

        Event event = mock(Event.class);
        when(event.getCapacity()).thenReturn(100);
        when(event.getTicketPrice()).thenReturn(null);

        prepareCustomerAndEvent(email, eventId, event);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> bookingService.createBooking(eventId, 2, email));

        assertEquals("Invalid event ticket price", exception.getMessage());
    }

    // TEST 11: Get customer bookings
    @Test
    void getCustomerBookings_success() {

        String email = "customer@example.com";

        List<Booking> bookings = List.of(
                mock(Booking.class),
                mock(Booking.class));

        when(bookingRepository.findByCustomerEmail(email))
                .thenReturn(bookings);

        List<Booking> result = bookingService.getCustomerBookings(email);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertSame(bookings, result);

        verify(bookingRepository).findByCustomerEmail(email);
    }

    // TEST 12: Get booking by ID successfully
    @Test
    void getBookingById_success() {

        Long bookingId = 1L;
        String email = "customer@example.com";

        Booking booking = mock(Booking.class);

        when(bookingRepository.findByIdAndCustomerEmail(bookingId, email))
                .thenReturn(Optional.of(booking));

        Booking result = bookingService.getBookingById(bookingId, email);

        assertNotNull(result);
        assertSame(booking, result);

        verify(bookingRepository)
                .findByIdAndCustomerEmail(bookingId, email);
    }

    // TEST 13: Booking not found
    @Test
    void getBookingById_notFound_throwsException() {

        Long bookingId = 999L;
        String email = "customer@example.com";

        when(bookingRepository.findByIdAndCustomerEmail(bookingId, email))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> bookingService.getBookingById(bookingId, email));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Booking not found", exception.getReason());
    }

    // TEST 14: Booking belongs to a different customer
    @Test
    void getBookingById_differentCustomer_throwsException() {

        Long bookingId = 1L;
        String email = "anothercustomer@example.com";

        when(bookingRepository.findByIdAndCustomerEmail(bookingId, email))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> bookingService.getBookingById(bookingId, email));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Booking not found", exception.getReason());
    }

    // TEST 15: Successful cancellation
    @Test
    void cancelBooking_success() {

        Long bookingId = 1L;
        Long eventId = 10L;
        String email = "customer@example.com";

        Event event = mock(Event.class);
        when(event.getId()).thenReturn(eventId);

        Booking booking = new Booking();
        booking.setEvent(event);
        booking.setStatus("CONFIRMED");

        when(bookingRepository.findByIdAndCustomerEmail(bookingId, email))
                .thenReturn(Optional.of(booking));

        when(eventRepository.findByIdForUpdate(eventId))
                .thenReturn(Optional.of(event));

        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Booking result = bookingService.cancelBooking(bookingId, email);

        assertNotNull(result);
        assertEquals("CANCELLED", result.getStatus());

        verify(entityManager).refresh(booking);
        verify(bookingRepository).save(booking);
    }

    // TEST 16: Already cancelled booking
    @Test
    void cancelBooking_alreadyCancelled_throwsException() {

        Long bookingId = 1L;
        Long eventId = 10L;
        String email = "customer@example.com";

        Event event = mock(Event.class);
        when(event.getId()).thenReturn(eventId);

        Booking booking = new Booking();
        booking.setEvent(event);
        booking.setStatus("CANCELLED");

        when(bookingRepository.findByIdAndCustomerEmail(bookingId, email))
                .thenReturn(Optional.of(booking));

        when(eventRepository.findByIdForUpdate(eventId))
                .thenReturn(Optional.of(event));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> bookingService.cancelBooking(bookingId, email));

        assertEquals("Booking is already cancelled", exception.getMessage());

        verify(entityManager).refresh(booking);
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    // TEST 17: Event not found during cancellation
    @Test
    void cancelBooking_eventNotFound_throwsException() {

        Long bookingId = 1L;
        Long eventId = 10L;
        String email = "customer@example.com";

        Event event = mock(Event.class);
        when(event.getId()).thenReturn(eventId);

        Booking booking = new Booking();
        booking.setEvent(event);
        booking.setStatus("CONFIRMED");

        when(bookingRepository.findByIdAndCustomerEmail(bookingId, email))
                .thenReturn(Optional.of(booking));

        when(eventRepository.findByIdForUpdate(eventId))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> bookingService.cancelBooking(bookingId, email));

        assertEquals("Event not found", exception.getMessage());

        verify(entityManager, never()).refresh(booking);
        verify(bookingRepository, never()).save(any(Booking.class));
    }
}
