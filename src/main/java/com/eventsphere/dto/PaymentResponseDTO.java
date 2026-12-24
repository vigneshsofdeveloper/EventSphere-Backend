
package com.eventsphere.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

import com.eventsphere.entity.Payment;

public class PaymentResponseDTO {

    private Long paymentId;
    private Long bookingId;
    private BigDecimal amount;
    private String paymentStatus;
    private String bookingStatus;
    private LocalDateTime paymentDate;
    private boolean emailSent;

    private List<TicketResponseDTO> tickets = new ArrayList<>();

    public PaymentResponseDTO(
            Payment payment,
            boolean emailSent,
            List<TicketResponseDTO> tickets) {

        this.paymentId = payment.getId();
        this.bookingId = payment.getBooking().getId();
        this.amount = payment.getAmount();
        this.paymentStatus = payment.getStatus();
        this.bookingStatus = payment.getBooking().getStatus();
        this.paymentDate = payment.getPaymentDate();
        this.emailSent = emailSent;
        this.tickets = tickets;
    }

    // Retain the original constructor for compatibility
    public PaymentResponseDTO(Payment payment, boolean emailSent) {
        this(payment, emailSent, new ArrayList<>());
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public String getBookingStatus() {
        return bookingStatus;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public boolean isEmailSent() {
        return emailSent;
    }

    public List<TicketResponseDTO> getTickets() {
        return tickets;
    }
}
