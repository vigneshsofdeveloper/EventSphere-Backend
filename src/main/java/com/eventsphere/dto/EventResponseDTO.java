
package com.eventsphere.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.eventsphere.entity.Event;

public class EventResponseDTO {

    private Long id;

    private String title;

    private String description;

    private String venue;

    private String imageUrl;

    private LocalDateTime startDateTime;

    private LocalDateTime endDateTime;

    private Integer capacity;

    private Integer bookedTickets;

    private Integer availableTickets;

    private BigDecimal ticketPrice;

    private LocalDateTime createdAt;

    private Long organizerId;

    private String organizerName;

    private String organizerEmail;

    private Long categoryId;

    private String categoryName;

    public EventResponseDTO(Event event) {

        this.id = event.getId();

        this.title = event.getTitle();

        this.description = event.getDescription();

        this.venue = event.getVenue();

        this.imageUrl = event.getImageUrl();

        this.startDateTime = event.getStartDateTime();

        this.endDateTime = event.getEndDateTime();

        this.capacity = event.getCapacity();

        this.bookedTickets = event.getBookedTickets();

        this.availableTickets = event.getAvailableTickets();

        this.ticketPrice = event.getTicketPrice();

        this.createdAt = event.getCreatedAt();

        if (event.getOrganizer() != null) {
            this.organizerId = event.getOrganizer().getId();
            this.organizerName = event.getOrganizer().getFullName();
            this.organizerEmail = event.getOrganizer().getEmail();
        }

        if (event.getCategory() != null) {
            this.categoryId = event.getCategory().getId();
            this.categoryName = event.getCategory().getName();
        }
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getVenue() {
        return venue;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public Integer getBookedTickets() {
        return bookedTickets;
    }

    public Integer getAvailableTickets() {
        return availableTickets;
    }

    public BigDecimal getTicketPrice() {
        return ticketPrice;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Long getOrganizerId() {
        return organizerId;
    }

    public String getOrganizerName() {
        return organizerName;
    }

    public String getOrganizerEmail() {
        return organizerEmail;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }
}
