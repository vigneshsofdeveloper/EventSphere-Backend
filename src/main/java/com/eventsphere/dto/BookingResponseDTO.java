
package com.eventsphere.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.eventsphere.entity.Booking;

public class BookingResponseDTO {

    private Long id;
    private Long eventId;
    private String eventTitle;
    private String eventImageUrl;
    private String customerEmail;
    private Integer quantity;
    private BigDecimal totalAmount;
    private String status;
    private LocalDateTime bookingDate;

    public BookingResponseDTO(Booking booking) {
        this.id = booking.getId();
        this.eventId = booking.getEvent().getId();
        this.eventTitle = booking.getEvent().getTitle();
        this.eventImageUrl = booking.getEvent().getImageUrl();
        this.customerEmail = booking.getCustomer().getEmail();
        this.quantity = booking.getQuantity();
        this.totalAmount = booking.getTotalAmount();
        this.status = booking.getStatus();
        this.bookingDate = booking.getBookingDate();
    }

    public Long getId() {
        return id;
    }

    public Long getEventId() {
        return eventId;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public String getEventImageUrl() {
        return eventImageUrl;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getBookingDate() {
        return bookingDate;
    }
}
