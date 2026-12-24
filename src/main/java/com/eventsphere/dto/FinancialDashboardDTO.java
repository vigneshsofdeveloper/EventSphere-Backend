
package com.eventsphere.dto;

import java.math.BigDecimal;
import java.util.List;

public class FinancialDashboardDTO {

    private BigDecimal totalRevenue;
    private BigDecimal totalExpenses;
    private BigDecimal netProfit;

    private Integer totalEvents;

    private List<EventFinancialSummaryDTO> events;

    public FinancialDashboardDTO(
            BigDecimal totalRevenue,
            BigDecimal totalExpenses,
            Integer totalEvents,
            List<EventFinancialSummaryDTO> events) {

        this.totalRevenue = totalRevenue;
        this.totalExpenses = totalExpenses;
        this.netProfit = totalRevenue.subtract(totalExpenses);
        this.totalEvents = totalEvents;
        this.events = events;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public BigDecimal getTotalExpenses() {
        return totalExpenses;
    }

    public BigDecimal getNetProfit() {
        return netProfit;
    }

    public Integer getTotalEvents() {
        return totalEvents;
    }

    public List<EventFinancialSummaryDTO> getEvents() {
        return events;
    }
}
