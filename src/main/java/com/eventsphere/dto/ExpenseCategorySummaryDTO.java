
package com.eventsphere.dto;

import java.math.BigDecimal;

public class ExpenseCategorySummaryDTO {

    private String category;
    private BigDecimal totalAmount;
    private Long expenseCount;

    public ExpenseCategorySummaryDTO(
            String category,
            BigDecimal totalAmount,
            Long expenseCount) {

        this.category = category;
        this.totalAmount = totalAmount;
        this.expenseCount = expenseCount;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public Long getExpenseCount() {
        return expenseCount;
    }
}