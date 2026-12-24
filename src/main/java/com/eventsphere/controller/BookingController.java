
package com.eventsphere.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.eventsphere.dto.BookingRequestDTO;
import com.eventsphere.dto.BookingResponseDTO;
import com.eventsphere.entity.Booking;
import com.eventsphere.service.BookingService;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // ==========================================
    // CUSTOMER BOOKING MANAGEMENT
    // ==========================================

    // 1. CREATE BOOKING
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<BookingResponseDTO> createBooking(
            @Valid @RequestBody BookingRequestDTO request,
            Authentication authentication) {

        Booking booking = bookingService.createBooking(
                request.getEventId(),
                request.getQuantity(),
                authentication.getName()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new BookingResponseDTO(booking));
    }

    // 2. GET ALL BOOKINGS FOR LOGGED-IN CUSTOMER
    @GetMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<BookingResponseDTO>> getMyBookings(
            Authentication authentication) {

        List<BookingResponseDTO> bookings =
                bookingService.getCustomerBookings(
                        authentication.getName())
                .stream()
                .map(BookingResponseDTO::new)
                .toList();

        return ResponseEntity.ok(bookings);
    }

    // 3. GET BOOKING BY ID
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<BookingResponseDTO> getBookingById(
            @PathVariable Long id,
            Authentication authentication) {

        Booking booking = bookingService.getBookingById(
                id,
                authentication.getName()
        );

        return ResponseEntity.ok(
                new BookingResponseDTO(booking)
        );
    }

    // 4. CANCEL BOOKING
    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<BookingResponseDTO> cancelBooking(
            @PathVariable Long id,
            Authentication authentication) {

        Booking booking = bookingService.cancelBooking(
                id,
                authentication.getName()
        );

        return ResponseEntity.ok(
                new BookingResponseDTO(booking)
        );
    }

    // ==========================================
    // ORGANIZER BOOKING MANAGEMENT
    // ==========================================

    // 5. GET BOOKINGS FOR ORGANIZER'S OWN EVENTS
    @GetMapping("/organizer")
    @PreAuthorize("hasAnyRole('ADMIN', 'ORGANIZER')")
    public ResponseEntity<List<BookingResponseDTO>> getOrganizerBookings(
            Authentication authentication) {

        List<BookingResponseDTO> bookings =
                bookingService.getOrganizerBookings(
                        authentication.getName())
                .stream()
                .map(BookingResponseDTO::new)
                .toList();

        return ResponseEntity.ok(bookings);
    }
}
