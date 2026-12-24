
package com.eventsphere.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Optional;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;

import com.eventsphere.dto.PaymentResponseDTO;
import com.eventsphere.entity.Booking;
import com.eventsphere.entity.Event;
import com.eventsphere.entity.Payment;
import com.eventsphere.entity.User;
import com.eventsphere.repository.BookingRepository;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.PaymentRepository;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private EntityManager entityManager;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private PaymentService paymentService;

    private final String email = "customer@example.com";
    private final Long bookingId = 1L;
    private final Long eventId = 10L;

    private Booking createPendingBooking() {

        Booking booking = new Booking();

        // Assign booking ID for testing
        booking.setId(bookingId);

        Event event = mock(Event.class);
        when(event.getId()).thenReturn(eventId);

        User customer = new User();
        customer.setEmail(email);

        booking.setEvent(event);
        booking.setCustomer(customer);
        booking.setQuantity(2);
        booking.setTotalAmount(new BigDecimal("1798"));
        booking.setStatus("PENDING");

        return booking;
    }

    private void prepareBooking(Booking booking) {

        when(bookingRepository.findByIdAndCustomerEmail(
                bookingId, email))
                .thenReturn(Optional.of(booking));

        when(eventRepository.findByIdForUpdate(eventId))
                .thenReturn(Optional.of(booking.getEvent()));
    }

    // TEST 1: Successful payment
    @Test
    void processPayment_successfulPayment() {

        Booking booking = createPendingBooking();
        prepareBooking(booking);

        when(paymentRepository.findByBookingId(bookingId))
                .thenReturn(Optional.empty());

        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PaymentResponseDTO result =
                paymentService.processPayment(bookingId, true, email);

        assertNotNull(result);
        assertEquals("SUCCESS", result.getPaymentStatus());
        assertEquals("CONFIRMED", result.getBookingStatus());
        assertEquals(bookingId, result.getBookingId());
        assertEquals(new BigDecimal("1798"), result.getAmount());
        assertTrue(result.isEmailSent());

        assertEquals("CONFIRMED", booking.getStatus());

        verify(bookingRepository).save(booking);
        verify(paymentRepository).save(any(Payment.class));
        verify(emailService).sendBookingConfirmation(booking);
    }

    // TEST 2: Failed payment
    @Test
    void processPayment_failedPayment() {

        Booking booking = createPendingBooking();
        prepareBooking(booking);

        when(paymentRepository.findByBookingId(bookingId))
                .thenReturn(Optional.empty());

        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PaymentResponseDTO result =
                paymentService.processPayment(bookingId, false, email);

        assertNotNull(result);
        assertEquals("FAILED", result.getPaymentStatus());
        assertEquals("CANCELLED", result.getBookingStatus());
        assertEquals(bookingId, result.getBookingId());
        assertEquals(new BigDecimal("1798"), result.getAmount());
        assertFalse(result.isEmailSent());

        assertEquals("CANCELLED", booking.getStatus());

        verify(bookingRepository).save(booking);
        verify(paymentRepository).save(any(Payment.class));

        verify(emailService, never())
                .sendBookingConfirmation(any(Booking.class));
    }

    // TEST 3: Null payment result
    @Test
    void processPayment_nullResult_throwsException() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.processPayment(
                        bookingId, null, email));

        assertEquals(
                "Payment result is required",
                exception.getMessage()
        );

        verifyNoInteractions(
                bookingRepository,
                eventRepository,
                paymentRepository,
                entityManager,
                emailService
        );
    }

    // TEST 4: Booking not found
    @Test
    void processPayment_bookingNotFound_throwsException() {

        when(bookingRepository.findByIdAndCustomerEmail(
                bookingId, email))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> paymentService.processPayment(
                        bookingId, true, email));

        assertEquals("Booking not found", exception.getMessage());

        verifyNoInteractions(
                eventRepository,
                paymentRepository,
                entityManager,
                emailService
        );
    }

    // TEST 5: Event not found
    @Test
    void processPayment_eventNotFound_throwsException() {

        Booking booking = createPendingBooking();

        when(bookingRepository.findByIdAndCustomerEmail(
                bookingId, email))
                .thenReturn(Optional.of(booking));

        when(eventRepository.findByIdForUpdate(eventId))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> paymentService.processPayment(
                        bookingId, true, email));

        assertEquals("Event not found", exception.getMessage());

        verify(entityManager, never()).refresh(booking);

        verify(paymentRepository, never())
                .save(any(Payment.class));

        verify(emailService, never())
                .sendBookingConfirmation(any(Booking.class));
    }

    // TEST 6: Booking is not pending
    @Test
    void processPayment_nonPendingBooking_throwsException() {

        Booking booking = createPendingBooking();
        booking.setStatus("CONFIRMED");

        prepareBooking(booking);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> paymentService.processPayment(
                        bookingId, true, email));

        assertEquals(
                "Payment is allowed only for pending bookings",
                exception.getMessage()
        );

        verify(paymentRepository, never())
                .save(any(Payment.class));

        verify(bookingRepository, never())
                .save(any(Booking.class));
    }

    // TEST 7: Duplicate payment
    @Test
    void processPayment_duplicatePayment_throwsException() {

        Booking booking = createPendingBooking();
        prepareBooking(booking);

        Payment existingPayment = new Payment();

        when(paymentRepository.findByBookingId(bookingId))
                .thenReturn(Optional.of(existingPayment));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> paymentService.processPayment(
                        bookingId, true, email));

        assertEquals(
                "Payment has already been processed",
                exception.getMessage()
        );

        verify(paymentRepository, never())
                .save(any(Payment.class));

        verify(bookingRepository, never())
                .save(any(Booking.class));

        verify(emailService, never())
                .sendBookingConfirmation(any(Booking.class));
    }

    // TEST 8: Email failure should not cancel successful payment
    @Test
    void processPayment_emailFailure_paymentStillSuccessful() {

        Booking booking = createPendingBooking();
        prepareBooking(booking);

        when(paymentRepository.findByBookingId(bookingId))
                .thenReturn(Optional.empty());

        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        doThrow(new MailSendException("Email server unavailable"))
                .when(emailService)
                .sendBookingConfirmation(booking);

        PaymentResponseDTO result =
                paymentService.processPayment(bookingId, true, email);

        assertNotNull(result);
        assertEquals("SUCCESS", result.getPaymentStatus());
        assertEquals("CONFIRMED", result.getBookingStatus());
        assertEquals(bookingId, result.getBookingId());
        assertFalse(result.isEmailSent());

        assertEquals("CONFIRMED", booking.getStatus());

        verify(paymentRepository).save(any(Payment.class));
        verify(emailService).sendBookingConfirmation(booking);
    }
}
