
package com.eventsphere.dto;

import java.math.BigDecimal;

public class EventFinancialSummaryDTO {

    private Long eventId;
    private String eventTitle;

    private BigDecimal totalRevenue;
    private BigDecimal totalExpenses;
    private BigDecimal netProfit;

    private BigDecimal profitMargin;

    public EventFinancialSummaryDTO(
            Long eventId,
            String eventTitle,
            BigDecimal totalRevenue,
            BigDecimal totalExpenses) {

        this.eventId = eventId;
        this.eventTitle = eventTitle;

        this.totalRevenue = totalRevenue;
        this.totalExpenses = totalExpenses;

        this.netProfit = totalRevenue.subtract(totalExpenses);

        if (totalRevenue.compareTo(BigDecimal.ZERO) > 0) {

            this.profitMargin = netProfit
                    .multiply(BigDecimal.valueOf(100))
                    .divide(
                            totalRevenue,
                            2,
                            java.math.RoundingMode.HALF_UP
                    );

        } else {
            this.profitMargin = BigDecimal.ZERO;
        }
    }

    public Long getEventId() {
        return eventId;
    }

    public String getEventTitle() {
        return eventTitle;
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

    public BigDecimal getProfitMargin() {
        return profitMargin;
    }
}
