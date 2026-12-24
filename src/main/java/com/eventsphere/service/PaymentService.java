
package com.eventsphere.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.mail.MailException;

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
    private final EmailService emailService;
    private final TicketService ticketService;

    public PaymentService(
            PaymentRepository paymentRepository,
            BookingRepository bookingRepository,
            EventRepository eventRepository,
            EntityManager entityManager,
            EmailService emailService,
            TicketService ticketService) {

        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.entityManager = entityManager;
        this.emailService = emailService;
        this.ticketService = ticketService;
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

        boolean emailSent = false;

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

            // Send email only after successful payment
            try {

                emailService.sendBookingConfirmation(booking);

                emailSent = true;

                System.out.println(
                        "Booking confirmation email sent to: "
                        + booking.getCustomer().getEmail());

            } catch (MailException e) {

                emailSent = false;

                // Email failure should not cancel successful payment
                System.err.println(
                        "Failed to send booking confirmation email: "
                        + e.getMessage());
            }
        }

        // Return payment, booking, email and ticket information
        return new PaymentResponseDTO(
                savedPayment,
                emailSent,
                generatedTickets);
    }
}
