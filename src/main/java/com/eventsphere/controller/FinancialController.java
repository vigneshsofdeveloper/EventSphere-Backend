
package com.eventsphere.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.eventsphere.dto.EventExpenseRequestDTO;
import com.eventsphere.dto.EventExpenseResponseDTO;
import com.eventsphere.dto.ExpenseCategorySummaryDTO;
import com.eventsphere.dto.FinancialDashboardDTO;
import com.eventsphere.dto.MonthlyFinancialSummaryDTO;

import com.eventsphere.service.EventExpenseService;
import com.eventsphere.service.FinancialService;

@RestController
@RequestMapping("/api/finance")
public class FinancialController {

    private final FinancialService financialService;
    private final EventExpenseService expenseService;

    public FinancialController(
            FinancialService financialService,
            EventExpenseService expenseService) {

        this.financialService = financialService;
        this.expenseService = expenseService;
    }

    private boolean isAdmin(Authentication authentication) {

        return authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
    }

    // Financial dashboard summary
    @GetMapping("/summary")
    public FinancialDashboardDTO getFinancialSummary(
            Authentication authentication) {

        return financialService.getDashboardSummary(
                authentication.getName(),
                isAdmin(authentication)
        );
    }

    // Add an expense to an event
    @PostMapping("/events/{eventId}/expenses")
    public EventExpenseResponseDTO addExpense(
            @PathVariable Long eventId,
            @RequestBody EventExpenseRequestDTO request,
            Authentication authentication) {

        return expenseService.addExpense(
                eventId,
                request,
                authentication.getName(),
                isAdmin(authentication)
        );
    }

    // Get all expenses for an event
    @GetMapping("/events/{eventId}/expenses")
    public List<EventExpenseResponseDTO> getExpenses(
            @PathVariable Long eventId,
            Authentication authentication) {

        return expenseService.getExpensesByEvent(
                eventId,
                authentication.getName(),
                isAdmin(authentication)
        );
    }

    // Get category-wise expense summary for an event
    @GetMapping("/events/{eventId}/expense-categories")
    public List<ExpenseCategorySummaryDTO> getExpenseCategorySummary(
            @PathVariable Long eventId,
            Authentication authentication) {

        return expenseService.getCategorySummaryByEvent(
                eventId,
                authentication.getName(),
                isAdmin(authentication)
        );
    }

    // Overall category-wise expense summary
    @GetMapping("/expense-categories")
    public List<ExpenseCategorySummaryDTO> getOverallExpenseCategorySummary(
            Authentication authentication) {

        return financialService.getOverallExpenseCategorySummary(
                authentication.getName(),
                isAdmin(authentication)
        );
    }

    // Monthly financial analytics
    @GetMapping("/monthly-summary")
    public List<MonthlyFinancialSummaryDTO> getMonthlyFinancialSummary(
            Authentication authentication) {

        return financialService.getMonthlyFinancialSummary(
                authentication.getName(),
                isAdmin(authentication)
        );
    }

    // Update an existing expense
    @PutMapping("/expenses/{expenseId}")
    public EventExpenseResponseDTO updateExpense(
            @PathVariable Long expenseId,
            @RequestBody EventExpenseRequestDTO request,
            Authentication authentication) {

        return expenseService.updateExpense(
                expenseId,
                request,
                authentication.getName(),
                isAdmin(authentication)
        );
    }

    // Delete an expense
    @DeleteMapping("/expenses/{expenseId}")
    public String deleteExpense(
            @PathVariable Long expenseId,
            Authentication authentication) {

        expenseService.deleteExpense(
                expenseId,
                authentication.getName(),
                isAdmin(authentication)
        );

        return "Expense deleted successfully";
    }
}
