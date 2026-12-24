
package com.eventsphere.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.eventsphere.entity.EventExpense;

public class EventExpenseResponseDTO {

    private Long id;
    private Long eventId;
    private String eventTitle;
    private String category;
    private String description;
    private BigDecimal amount;
    private LocalDate expenseDate;
    private LocalDateTime createdAt;

    public EventExpenseResponseDTO(EventExpense expense) {

        this.id = expense.getId();

        this.eventId = expense.getEvent().getId();

        this.eventTitle = expense.getEvent().getTitle();

        this.category = expense.getCategory();

        this.description = expense.getDescription();

        this.amount = expense.getAmount();

        this.expenseDate = expense.getExpenseDate();

        this.createdAt = expense.getCreatedAt();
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

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getExpenseDate() {
        return expenseDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
