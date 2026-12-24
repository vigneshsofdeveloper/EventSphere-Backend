
package com.eventsphere.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.eventsphere.dto.PaymentRequestDTO;
import com.eventsphere.dto.PaymentResponseDTO;
import com.eventsphere.service.PaymentService;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // PROCESS PAYMENT
    @PostMapping("/{bookingId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PaymentResponseDTO> processPayment(
            @PathVariable Long bookingId,
            @Valid @RequestBody PaymentRequestDTO request,
            Authentication authentication) {

        PaymentResponseDTO response = paymentService.processPayment(
                bookingId,
                request.getSimulateSuccess(),
                authentication.getName()
        );

        return ResponseEntity.ok(response);
    }
}
