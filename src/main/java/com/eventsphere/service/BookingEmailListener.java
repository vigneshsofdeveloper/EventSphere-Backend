
package com.eventsphere.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger logger =
            LoggerFactory.getLogger(BookingEmailListener.class);

    private final BookingRepository bookingRepository;
    private final EmailService emailService;

    public BookingEmailListener(
            BookingRepository bookingRepository,
            EmailService emailService) {

        this.bookingRepository = bookingRepository;
        this.emailService = emailService;
    }

    @Async
    @TransactionalEventListener(
        phase = TransactionPhase.AFTER_COMMIT
    )
    @Transactional(
        propagation = Propagation.REQUIRES_NEW,
        readOnly = true
    )
    public void sendBookingConfirmation(Long bookingId) {

        logger.info(
                "Booking email listener triggered for booking: {}",
                bookingId);

        try {
            Booking booking = bookingRepository.findById(bookingId)
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "Booking not found: " + bookingId));

            emailService.sendBookingConfirmation(booking);

            logger.info(
                    "Booking confirmation email sent successfully for booking: {}",
                    bookingId);

        } catch (Exception e) {

            logger.error(
                    "Failed to send confirmation email for booking: {}",
                    bookingId,
                    e);
        }
    }
}
