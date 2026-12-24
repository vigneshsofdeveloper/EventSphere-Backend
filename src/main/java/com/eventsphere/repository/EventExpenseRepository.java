
package com.eventsphere.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.eventsphere.dto.ExpenseCategorySummaryDTO;
import com.eventsphere.entity.EventExpense;

public interface EventExpenseRepository
        extends JpaRepository<EventExpense, Long> {

    // Find expenses for an event
    List<EventExpense> findByEvent_IdOrderByExpenseDateDesc(Long eventId);

    // Total expenses for a particular event
    @Query("""
        SELECT COALESCE(SUM(e.amount), 0)
        FROM EventExpense e
        WHERE e.event.id = :eventId
    """)
    BigDecimal getTotalExpensesByEventId(
            @Param("eventId") Long eventId);

    // Total expenses for an organizer
    @Query("""
        SELECT COALESCE(SUM(e.amount), 0)
        FROM EventExpense e
        WHERE e.event.organizer.id = :organizerId
    """)
    BigDecimal getTotalExpensesByOrganizerId(
            @Param("organizerId") Long organizerId);

    // Total expenses across all events (Admin)
    @Query("""
        SELECT COALESCE(SUM(e.amount), 0)
        FROM EventExpense e
    """)
    BigDecimal getTotalExpensesForAdmin();

    // Category-wise expenses for a particular event
    @Query("""
        SELECT new com.eventsphere.dto.ExpenseCategorySummaryDTO(
            e.category,
            SUM(e.amount),
            COUNT(e.id)
        )
        FROM EventExpense e
        WHERE e.event.id = :eventId
        GROUP BY e.category
        ORDER BY e.category
    """)
    List<ExpenseCategorySummaryDTO> getCategorySummaryByEventId(
            @Param("eventId") Long eventId);

    // Category-wise expenses for an organizer
    @Query("""
        SELECT new com.eventsphere.dto.ExpenseCategorySummaryDTO(
            e.category,
            SUM(e.amount),
            COUNT(e.id)
        )
        FROM EventExpense e
        WHERE e.event.organizer.id = :organizerId
        GROUP BY e.category
        ORDER BY e.category
    """)
    List<ExpenseCategorySummaryDTO> getCategorySummaryByOrganizerId(
            @Param("organizerId") Long organizerId);

    // Category-wise expenses across all events (Admin)
    @Query("""
        SELECT new com.eventsphere.dto.ExpenseCategorySummaryDTO(
            e.category,
            SUM(e.amount),
            COUNT(e.id)
        )
        FROM EventExpense e
        GROUP BY e.category
        ORDER BY e.category
    """)
    List<ExpenseCategorySummaryDTO> getCategorySummaryForAdmin();

    // Monthly expenses for Admin
    @Query("""
        SELECT YEAR(e.expenseDate),
               MONTH(e.expenseDate),
               SUM(e.amount)
        FROM EventExpense e
        GROUP BY YEAR(e.expenseDate), MONTH(e.expenseDate)
        ORDER BY YEAR(e.expenseDate), MONTH(e.expenseDate)
    """)
    List<Object[]> getMonthlyExpensesForAdmin();

    // Monthly expenses for Organizer
    @Query("""
        SELECT YEAR(e.expenseDate),
               MONTH(e.expenseDate),
               SUM(e.amount)
        FROM EventExpense e
        WHERE e.event.organizer.id = :organizerId
        GROUP BY YEAR(e.expenseDate), MONTH(e.expenseDate)
        ORDER BY YEAR(e.expenseDate), MONTH(e.expenseDate)
    """)
    List<Object[]> getMonthlyExpensesByOrganizerId(
            @Param("organizerId") Long organizerId);
}
