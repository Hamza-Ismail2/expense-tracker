package com.expense_tracker.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsSummaryDTO {
    private BigDecimal totalExpenses;
    private BigDecimal averageExpense;
    private Integer transactionCount;
    private BigDecimal highestExpense;
    private BigDecimal lowestExpense;
    private Map<String, BigDecimal> categoryBreakdown;
    private Map<String, BigDecimal> monthlyTrend;
}

