
package com.eventsphere.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.eventsphere.dto.EventExpenseRequestDTO;
import com.eventsphere.dto.EventExpenseResponseDTO;
import com.eventsphere.dto.ExpenseCategorySummaryDTO;
import com.eventsphere.entity.Event;
import com.eventsphere.entity.EventExpense;
import com.eventsphere.repository.EventExpenseRepository;

@Service
public class EventExpenseService {

    private final EventExpenseRepository expenseRepository;
    private final EventService eventService;

    public EventExpenseService(
            EventExpenseRepository expenseRepository,
            EventService eventService) {

        this.expenseRepository = expenseRepository;
        this.eventService = eventService;
    }

    // CHECK EVENT OWNERSHIP
    private void checkEventOwnership(
            Event event,
            String userEmail,
            boolean isAdmin) {

        if (isAdmin) {
            return;
        }

        if (event.getOrganizer() == null
                || !event.getOrganizer().getEmail()
                        .equalsIgnoreCase(userEmail)) {

            throw new AccessDeniedException(
                    "You are not allowed to manage expenses for this event");
        }
    }

    // VALIDATE EXPENSE DATA
    private void validateExpense(EventExpenseRequestDTO request) {

        if (request.getCategory() == null
                || request.getCategory().isBlank()) {

            throw new IllegalArgumentException(
                    "Expense category is required");
        }

        if (request.getCategory().trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Expense category cannot exceed 100 characters");
        }

        if (request.getDescription() != null
                && request.getDescription().length() > 1000) {

            throw new IllegalArgumentException(
                    "Description cannot exceed 1000 characters");
        }

        if (request.getAmount() == null
                || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Expense amount must be greater than zero");
        }

        if (request.getAmount().scale() > 2) {
            throw new IllegalArgumentException(
                    "Expense amount cannot have more than two decimal places");
        }

        if (request.getAmount().precision() > 12) {
            throw new IllegalArgumentException(
                    "Expense amount is too large");
        }
    }

    // 1. ADD EXPENSE
    @Transactional
    public EventExpenseResponseDTO addExpense(
            Long eventId,
            EventExpenseRequestDTO request,
            String userEmail,
            boolean isAdmin) {

        validateExpense(request);

        Event event = eventService.getEventById(eventId);

        checkEventOwnership(event, userEmail, isAdmin);

        EventExpense expense = new EventExpense();

        expense.setEvent(event);
        expense.setCategory(request.getCategory().trim().toUpperCase());
        expense.setDescription(request.getDescription());
        expense.setAmount(request.getAmount());

        expense.setExpenseDate(
                request.getExpenseDate() != null
                        ? request.getExpenseDate()
                        : LocalDate.now());

        EventExpense savedExpense = expenseRepository.save(expense);

        return new EventExpenseResponseDTO(savedExpense);
    }

    // 2. GET EXPENSES FOR AN EVENT
    @Transactional(readOnly = true)
    public List<EventExpenseResponseDTO> getExpensesByEvent(
            Long eventId,
            String userEmail,
            boolean isAdmin) {

        Event event = eventService.getEventById(eventId);

        checkEventOwnership(event, userEmail, isAdmin);

        return expenseRepository
                .findByEvent_IdOrderByExpenseDateDesc(eventId)
                .stream()
                .map(EventExpenseResponseDTO::new)
                .toList();
    }

    // 3. UPDATE EXPENSE
    @Transactional
    public EventExpenseResponseDTO updateExpense(
            Long expenseId,
            EventExpenseRequestDTO request,
            String userEmail,
            boolean isAdmin) {

        validateExpense(request);

        EventExpense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Expense not found"));

        checkEventOwnership(
                expense.getEvent(),
                userEmail,
                isAdmin);

        expense.setCategory(
                request.getCategory().trim().toUpperCase());

        expense.setDescription(request.getDescription());
        expense.setAmount(request.getAmount());

        if (request.getExpenseDate() != null) {
            expense.setExpenseDate(request.getExpenseDate());
        }

        EventExpense updatedExpense =
                expenseRepository.save(expense);

        return new EventExpenseResponseDTO(updatedExpense);
    }

    // 4. DELETE EXPENSE
    @Transactional
    public void deleteExpense(
            Long expenseId,
            String userEmail,
            boolean isAdmin) {

        EventExpense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Expense not found"));

        checkEventOwnership(
                expense.getEvent(),
                userEmail,
                isAdmin);

        expenseRepository.delete(expense);
    }

    // 5. GET CATEGORY-WISE EXPENSE SUMMARY FOR AN EVENT
    @Transactional(readOnly = true)
    public List<ExpenseCategorySummaryDTO> getCategorySummaryByEvent(
            Long eventId,
            String userEmail,
            boolean isAdmin) {

        Event event = eventService.getEventById(eventId);

        checkEventOwnership(event, userEmail, isAdmin);

        return expenseRepository.getCategorySummaryByEventId(eventId);
    }

}
