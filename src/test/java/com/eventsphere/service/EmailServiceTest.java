
package com.eventsphere.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;

import com.eventsphere.entity.Booking;
import com.eventsphere.entity.Event;
import com.eventsphere.entity.User;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailService emailService;

    // TEST 1: Confirmation email sent successfully
    @Test
    void sendBookingConfirmation_success() {

        User customer = new User();
        customer.setEmail("customer@example.com");

        Event event = mock(Event.class);

        when(event.getTitle()).thenReturn("Java Developer Conference");
        when(event.getVenue()).thenReturn("Bangalore Convention Centre");

        when(event.getStartDateTime()).thenReturn(
                LocalDateTime.of(2027, 1, 15, 10, 30));

        when(event.getEndDateTime()).thenReturn(
                LocalDateTime.of(2027, 1, 15, 17, 30));

        Booking booking = new Booking();
        booking.setId(101L);
        booking.setCustomer(customer);
        booking.setEvent(event);
        booking.setQuantity(2);
        booking.setTotalAmount(new BigDecimal("1798"));

        emailService.sendBookingConfirmation(booking);

        ArgumentCaptor<SimpleMailMessage> captor =
                ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();

        assertArrayEquals(
                new String[]{"customer@example.com"},
                message.getTo());

        assertEquals(
                "EventSphere - Booking Confirmation",
                message.getSubject());

        String body = message.getText();

        assertNotNull(body);
        assertTrue(body.contains("Your payment was successful!"));
        assertTrue(body.contains("Booking ID: 101"));
        assertTrue(body.contains("Event Name: Java Developer Conference"));
        assertTrue(body.contains("Bangalore Convention Centre"));
        assertTrue(body.contains("Tickets: 2"));
        assertTrue(body.contains("Total Amount: Rs. 1798"));
        assertTrue(body.contains("Booking Status: CONFIRMED"));
        assertTrue(body.contains("Payment Status: SUCCESS"));

        assertTrue(body.contains("15-01-2027 10:30"));
        assertTrue(body.contains("15-01-2027 05:30"));
    }

    // TEST 2: Missing event dates
    @Test
    void sendBookingConfirmation_missingEventDates() {

        User customer = new User();
        customer.setEmail("customer@example.com");

        Event event = mock(Event.class);

        when(event.getTitle()).thenReturn("Music Festival");
        when(event.getVenue()).thenReturn("Bangalore Stadium");

        when(event.getStartDateTime()).thenReturn(null);
        when(event.getEndDateTime()).thenReturn(null);

        Booking booking = new Booking();
        booking.setId(102L);
        booking.setCustomer(customer);
        booking.setEvent(event);
        booking.setQuantity(1);
        booking.setTotalAmount(new BigDecimal("899"));

        emailService.sendBookingConfirmation(booking);

        ArgumentCaptor<SimpleMailMessage> captor =
                ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(mailSender).send(captor.capture());

        String body = captor.getValue().getText();

        assertNotNull(body);
        assertTrue(body.contains("Event Start: Not specified"));
        assertTrue(body.contains("Event End: Not specified"));
    }

    // TEST 3: Email sending failure
    @Test
    void sendBookingConfirmation_emailFailure_throwsException() {

        User customer = new User();
        customer.setEmail("customer@example.com");

        Event event = mock(Event.class);

        when(event.getTitle()).thenReturn("Music Festival");
        when(event.getVenue()).thenReturn("Bangalore Stadium");

        Booking booking = new Booking();
        booking.setId(103L);
        booking.setCustomer(customer);
        booking.setEvent(event);
        booking.setQuantity(1);
        booking.setTotalAmount(new BigDecimal("899"));

        doThrow(new MailSendException("Email server unavailable"))
                .when(mailSender)
                .send(any(SimpleMailMessage.class));

        assertThrows(
                MailSendException.class,
                () -> emailService.sendBookingConfirmation(booking));

        verify(mailSender).send(any(SimpleMailMessage.class));
    }
}
