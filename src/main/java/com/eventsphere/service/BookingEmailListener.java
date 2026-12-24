
package com.eventsphere.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

import com.eventsphere.entity.Booking;
import com.eventsphere.repository.BookingRepository;

@Component
public class BookingEmailListener {

    private final BookingRepository bookingRepository;
    private final EmailService emailService;

    public BookingEmailListener(
            BookingRepository bookingRepository,
            EmailService emailService) {

        this.bookingRepository = bookingRepository;
        this.emailService = emailService;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(
        propagation = Propagation.REQUIRES_NEW,
        readOnly = true
    )
    public void sendBookingConfirmation(Long bookingId) {

        try {
            Booking booking = bookingRepository.findById(bookingId)
                    .orElseThrow(() ->
                            new RuntimeException(
                                "Booking not found: " + bookingId));

            emailService.sendBookingConfirmation(booking);

            System.out.println(
                    "Booking confirmation email sent for booking: "
                    + bookingId);

        } catch (Exception e) {
            System.err.println(
                    "Failed to send confirmation email for booking "
                    + bookingId + ": " + e.getMessage());
        }
    }
}
