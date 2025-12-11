package com.expense_tracker.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuickStatsDTO {
    private BigDecimal todaySpending;
    private BigDecimal weekSpending;
    private BigDecimal monthSpending;
    private BigDecimal yearSpending;
    private Integer budgetsExceeded;
    private Integer goalsAchieved;
    private BigDecimal savingsThisMonth;
}

