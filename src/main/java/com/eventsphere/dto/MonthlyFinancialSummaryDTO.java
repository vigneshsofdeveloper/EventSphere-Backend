
package com.eventsphere.dto;

import java.math.BigDecimal;

public class MonthlyFinancialSummaryDTO {

    private Integer year;
    private Integer month;

    private BigDecimal totalRevenue;
    private BigDecimal totalExpenses;
    private BigDecimal netProfit;

    public MonthlyFinancialSummaryDTO(
            Integer year,
            Integer month,
            BigDecimal totalRevenue,
            BigDecimal totalExpenses) {

        this.year = year;
        this.month = month;
        this.totalRevenue = totalRevenue;
        this.totalExpenses = totalExpenses;

        this.netProfit = totalRevenue.subtract(totalExpenses);
    }

    public Integer getYear() {
        return year;
    }

    public Integer getMonth() {
        return month;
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
}
