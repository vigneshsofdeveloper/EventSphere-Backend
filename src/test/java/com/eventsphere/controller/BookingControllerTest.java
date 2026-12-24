
package com.eventsphere.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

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

import com.eventsphere.dto.BookingRequestDTO;
import com.eventsphere.dto.BookingResponseDTO;
import com.eventsphere.entity.Booking;
import com.eventsphere.entity.Event;
import com.eventsphere.entity.User;
import com.eventsphere.service.BookingService;

@ExtendWith(MockitoExtension.class)
class BookingControllerTest {

    @Mock
    private BookingService bookingService;

    @InjectMocks
    private BookingController bookingController;

    private Authentication authentication;
    private Booking booking;

    private final String email = "customer@example.com";

    @BeforeEach
    void setUp() {

        authentication =
                new UsernamePasswordAuthenticationToken(
                        email, null);

        Event event = new Event();
        event.setId(10L);
        event.setTitle("Java Conference");

        User customer = new User();
        customer.setEmail(email);

        booking = new Booking();
        booking.setId(1L);
        booking.setEvent(event);
        booking.setCustomer(customer);
        booking.setQuantity(2);
        booking.setTotalAmount(new BigDecimal("1000.00"));
        booking.setStatus("PENDING");
        booking.setBookingDate(LocalDateTime.of(
                2027, 1, 15, 10, 30));
    }

    // 1. TEST CREATE BOOKING

    @Test
    void createBooking_success() {

        BookingRequestDTO request = new BookingRequestDTO();
        request.setEventId(10L);
        request.setQuantity(2);

        when(bookingService.createBooking(
                10L, 2, email)).thenReturn(booking);

        ResponseEntity<BookingResponseDTO> response =
                bookingController.createBooking(
                        request, authentication);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());

        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals(10L, response.getBody().getEventId());
        assertEquals("Java Conference",
                response.getBody().getEventTitle());
        assertEquals(email,
                response.getBody().getCustomerEmail());
        assertEquals(2, response.getBody().getQuantity());
        assertEquals("PENDING", response.getBody().getStatus());

        verify(bookingService).createBooking(
                10L, 2, email);
    }

    // 2. TEST GET ALL CUSTOMER BOOKINGS

    @Test
    void getMyBookings_success() {

        when(bookingService.getCustomerBookings(email))
                .thenReturn(List.of(booking));

        ResponseEntity<List<BookingResponseDTO>> response =
                bookingController.getMyBookings(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());

        BookingResponseDTO result = response.getBody().get(0);

        assertEquals(1L, result.getId());
        assertEquals("Java Conference", result.getEventTitle());
        assertEquals(2, result.getQuantity());

        verify(bookingService).getCustomerBookings(email);
    }

    // 3. TEST GET BOOKING BY ID

    @Test
    void getBookingById_success() {

        when(bookingService.getBookingById(1L, email))
                .thenReturn(booking);

        ResponseEntity<BookingResponseDTO> response =
                bookingController.getBookingById(
                        1L, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals("Java Conference",
                response.getBody().getEventTitle());
        assertEquals("PENDING",
                response.getBody().getStatus());

        verify(bookingService).getBookingById(1L, email);
    }

    // 4. TEST CANCEL BOOKING

    @Test
    void cancelBooking_success() {

        booking.setStatus("CANCELLED");

        when(bookingService.cancelBooking(1L, email))
                .thenReturn(booking);

        ResponseEntity<BookingResponseDTO> response =
                bookingController.cancelBooking(
                        1L, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals("CANCELLED",
                response.getBody().getStatus());

        verify(bookingService).cancelBooking(1L, email);
    }
}
