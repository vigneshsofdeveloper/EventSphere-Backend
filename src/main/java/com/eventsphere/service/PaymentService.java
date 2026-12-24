
package com.eventsphere.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

import com.eventsphere.dto.PaymentResponseDTO;
import com.eventsphere.dto.TicketResponseDTO;
import com.eventsphere.entity.Booking;
import com.eventsphere.entity.Payment;
import com.eventsphere.repository.BookingRepository;
import com.eventsphere.repository.PaymentRepository;
import com.eventsphere.repository.EventRepository;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final EntityManager entityManager;
    private final TicketService ticketService;
    private final ApplicationEventPublisher eventPublisher;

    public PaymentService(
            PaymentRepository paymentRepository,
            BookingRepository bookingRepository,
            EventRepository eventRepository,
            EntityManager entityManager,
            TicketService ticketService,
            ApplicationEventPublisher eventPublisher) {

        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.entityManager = entityManager;
        this.ticketService = ticketService;
        this.eventPublisher = eventPublisher;
    }

    // PROCESS SIMULATED PAYMENT
    @Transactional
    public PaymentResponseDTO processPayment(
            Long bookingId,
            Boolean simulateSuccess,
            String email) {

        if (simulateSuccess == null) {
            throw new IllegalArgumentException(
                    "Payment result is required");
        }

        // Find booking belonging to logged-in customer
        Booking booking = bookingRepository
                .findByIdAndCustomerEmail(bookingId, email)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        // Lock event to prevent conflicting booking operations
        Long eventId = booking.getEvent().getId();

        eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() ->
                        new RuntimeException("Event not found"));

        // Refresh booking to get its latest status
        entityManager.refresh(booking);

        // Only pending bookings can be paid
        if (!"PENDING".equals(booking.getStatus())) {
            throw new RuntimeException(
                    "Payment is allowed only for pending bookings");
        }

        // Prevent duplicate payment records
        if (paymentRepository.findByBookingId(bookingId).isPresent()) {
            throw new RuntimeException(
                    "Payment has already been processed");
        }

        Payment payment = new Payment();

        payment.setBooking(booking);
        payment.setAmount(booking.getTotalAmount());

        List<TicketResponseDTO> generatedTickets =
                new ArrayList<>();

        if (simulateSuccess) {

            payment.setStatus("SUCCESS");
            booking.setStatus("CONFIRMED");

        } else {

            payment.setStatus("FAILED");
            booking.setStatus("CANCELLED");
        }

        // Save booking and payment
        bookingRepository.save(booking);

        Payment savedPayment = paymentRepository.save(payment);

        // Generate individual QR tickets only after success
        if (simulateSuccess) {

            generatedTickets =
                    ticketService.generateTickets(booking);

            // Queue confirmation email.
            // BookingEmailListener sends it asynchronously
            // after the transaction successfully commits.
            eventPublisher.publishEvent(booking.getId());

            System.out.println(
                    "Booking confirmation email queued for booking: "
                    + booking.getId());
        }

        // Return payment, booking and ticket information.
        // emailSent is false because background delivery
        // has not yet been confirmed.
        return new PaymentResponseDTO(
                savedPayment,
                false,
                generatedTickets);
    }
}
