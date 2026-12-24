
package com.eventsphere.service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.eventsphere.dto.EventFinancialSummaryDTO;
import com.eventsphere.dto.ExpenseCategorySummaryDTO;
import com.eventsphere.dto.FinancialDashboardDTO;
import com.eventsphere.dto.MonthlyFinancialSummaryDTO;

import com.eventsphere.entity.Event;
import com.eventsphere.entity.User;

import com.eventsphere.repository.EventExpenseRepository;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.PaymentRepository;
import com.eventsphere.repository.UserRepository;

@Service
public class FinancialService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;
    private final EventExpenseRepository expenseRepository;

    public FinancialService(
            EventRepository eventRepository,
            UserRepository userRepository,
            PaymentRepository paymentRepository,
            EventExpenseRepository expenseRepository) {

        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.paymentRepository = paymentRepository;
        this.expenseRepository = expenseRepository;
    }

    // Financial dashboard summary
    @Transactional(readOnly = true)
    public FinancialDashboardDTO getDashboardSummary(
            String userEmail,
            boolean isAdmin) {

        List<Event> events;

        if (isAdmin) {

            events = eventRepository.findAll();

        } else {

            User organizer = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Organizer not found"
                    ));

            events = eventRepository.findByOrganizer(organizer);
        }

        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal totalExpenses = BigDecimal.ZERO;

        List<EventFinancialSummaryDTO> eventSummaries =
                new java.util.ArrayList<>();

        for (Event event : events) {

            BigDecimal revenue =
                    paymentRepository.getTotalRevenueByEventId(event.getId());

            BigDecimal expenses =
                    expenseRepository.getTotalExpensesByEventId(event.getId());

            if (revenue == null) {
                revenue = BigDecimal.ZERO;
            }

            if (expenses == null) {
                expenses = BigDecimal.ZERO;
            }

            totalRevenue = totalRevenue.add(revenue);
            totalExpenses = totalExpenses.add(expenses);

            EventFinancialSummaryDTO summary =
                    new EventFinancialSummaryDTO(
                            event.getId(),
                            event.getTitle(),
                            revenue,
                            expenses
                    );

            eventSummaries.add(summary);
        }

        return new FinancialDashboardDTO(
                totalRevenue,
                totalExpenses,
                events.size(),
                eventSummaries
        );
    }

    // Overall category-wise expense summary
    @Transactional(readOnly = true)
    public List<ExpenseCategorySummaryDTO> getOverallExpenseCategorySummary(
            String userEmail,
            boolean isAdmin) {

        if (isAdmin) {

            return expenseRepository.getCategorySummaryForAdmin();
        }

        User organizer = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Organizer not found"
                ));

        return expenseRepository.getCategorySummaryByOrganizerId(
                organizer.getId()
        );
    }

    // Monthly financial analytics
    @Transactional(readOnly = true)
    public List<MonthlyFinancialSummaryDTO> getMonthlyFinancialSummary(
            String userEmail,
            boolean isAdmin) {

        List<Object[]> revenueData;
        List<Object[]> expenseData;

        if (isAdmin) {

            revenueData = paymentRepository.getMonthlyRevenueForAdmin();

            expenseData = expenseRepository.getMonthlyExpensesForAdmin();

        } else {

            User organizer = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Organizer not found"
                    ));

            revenueData = paymentRepository
                    .getMonthlyRevenueByOrganizerId(organizer.getId());

            expenseData = expenseRepository
                    .getMonthlyExpensesByOrganizerId(organizer.getId());
        }

        // Combine revenue and expenses by month
        Map<YearMonth, BigDecimal[]> monthlyData = new TreeMap<>();

        // Process monthly revenue
        for (Object[] row : revenueData) {

            int year = ((Number) row[0]).intValue();
            int month = ((Number) row[1]).intValue();

            BigDecimal revenue = (BigDecimal) row[2];

            YearMonth key = YearMonth.of(year, month);

            monthlyData.putIfAbsent(
                    key,
                    new BigDecimal[]{
                            BigDecimal.ZERO,
                            BigDecimal.ZERO
                    }
            );

            monthlyData.get(key)[0] = revenue;
        }

        // Process monthly expenses
        for (Object[] row : expenseData) {

            int year = ((Number) row[0]).intValue();
            int month = ((Number) row[1]).intValue();

            BigDecimal expenses = (BigDecimal) row[2];

            YearMonth key = YearMonth.of(year, month);

            monthlyData.putIfAbsent(
                    key,
                    new BigDecimal[]{
                            BigDecimal.ZERO,
                            BigDecimal.ZERO
                    }
            );

            monthlyData.get(key)[1] = expenses;
        }

        // Build monthly financial summaries
        List<MonthlyFinancialSummaryDTO> summaries =
                new java.util.ArrayList<>();

        for (Map.Entry<YearMonth, BigDecimal[]> entry
                : monthlyData.entrySet()) {

            YearMonth month = entry.getKey();

            BigDecimal revenue = entry.getValue()[0];
            BigDecimal expenses = entry.getValue()[1];

            summaries.add(new MonthlyFinancialSummaryDTO(
                    month.getYear(),
                    month.getMonthValue(),
                    revenue,
                    expenses
            ));
        }

        return summaries;
    }
}
