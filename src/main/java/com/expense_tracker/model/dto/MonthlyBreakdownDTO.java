package com.expense_tracker.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyBreakdownDTO {
    private String month;
    private Integer year;
    private BigDecimal totalExpenses;
    private BigDecimal totalIncome;
    private BigDecimal savings;
    private List<CategoryTotalDTO> categoryBreakdown;
    private Integer transactionCount;
}

