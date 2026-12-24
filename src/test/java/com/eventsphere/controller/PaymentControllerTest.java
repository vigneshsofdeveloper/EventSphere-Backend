
package com.eventsphere.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;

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

import com.eventsphere.dto.PaymentRequestDTO;
import com.eventsphere.dto.PaymentResponseDTO;
import com.eventsphere.entity.Booking;
import com.eventsphere.entity.Payment;
import com.eventsphere.service.PaymentService;

@ExtendWith(MockitoExtension.class)
class PaymentControllerTest {

    @Mock
    private PaymentService paymentService;

    @InjectMocks
    private PaymentController paymentController;

    private Authentication authentication;
    private Payment payment;
    private Booking booking;

    private final String email = "customer@example.com";

    @BeforeEach
    void setUp() {

        authentication =
                new UsernamePasswordAuthenticationToken(
                        email, null);

        booking = new Booking();
        booking.setId(1L);
        booking.setStatus("CONFIRMED");

        payment = new Payment();
        payment.setBooking(booking);
        payment.setAmount(new BigDecimal("1000.00"));
        payment.setStatus("SUCCESS");
    }

    // 1. TEST SUCCESSFUL PAYMENT PROCESSING

    @Test
    void processPayment_success() {

        PaymentRequestDTO request = new PaymentRequestDTO();
        request.setSimulateSuccess(true);

        PaymentResponseDTO paymentResponse =
                new PaymentResponseDTO(payment, true);

        when(paymentService.processPayment(
                1L, true, email))
                .thenReturn(paymentResponse);

        ResponseEntity<PaymentResponseDTO> response =
                paymentController.processPayment(
                        1L, request, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertNotNull(response.getBody());

        assertEquals(1L, response.getBody().getBookingId());

        assertEquals(
                new BigDecimal("1000.00"),
                response.getBody().getAmount()
        );

        assertEquals(
                "SUCCESS",
                response.getBody().getPaymentStatus()
        );

        assertEquals(
                "CONFIRMED",
                response.getBody().getBookingStatus()
        );

        assertTrue(response.getBody().isEmailSent());

        verify(paymentService).processPayment(
                1L, true, email);
    }

    // 2. TEST FAILED PAYMENT PROCESSING

    @Test
    void processPayment_failure() {

        booking.setStatus("CANCELLED");
        payment.setStatus("FAILED");

        PaymentRequestDTO request = new PaymentRequestDTO();
        request.setSimulateSuccess(false);

        PaymentResponseDTO paymentResponse =
                new PaymentResponseDTO(payment, false);

        when(paymentService.processPayment(
                1L, false, email))
                .thenReturn(paymentResponse);

        ResponseEntity<PaymentResponseDTO> response =
                paymentController.processPayment(
                        1L, request, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertNotNull(response.getBody());

        assertEquals(
                "FAILED",
                response.getBody().getPaymentStatus()
        );

        assertEquals(
                "CANCELLED",
                response.getBody().getBookingStatus()
        );

        assertFalse(response.getBody().isEmailSent());

        verify(paymentService).processPayment(
                1L, false, email);
    }

    // 3. TEST SUCCESSFUL PAYMENT WHEN EMAIL FAILS

    @Test
    void processPayment_successButEmailFailed() {

        PaymentRequestDTO request = new PaymentRequestDTO();
        request.setSimulateSuccess(true);

        PaymentResponseDTO paymentResponse =
                new PaymentResponseDTO(payment, false);

        when(paymentService.processPayment(
                1L, true, email))
                .thenReturn(paymentResponse);

        ResponseEntity<PaymentResponseDTO> response =
                paymentController.processPayment(
                        1L, request, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertNotNull(response.getBody());

        assertEquals(
                "SUCCESS",
                response.getBody().getPaymentStatus()
        );

        assertEquals(
                "CONFIRMED",
                response.getBody().getBookingStatus()
        );

        assertFalse(response.getBody().isEmailSent());

        verify(paymentService).processPayment(
                1L, true, email);
    }
}
