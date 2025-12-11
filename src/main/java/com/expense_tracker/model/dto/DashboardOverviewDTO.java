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
public class DashboardOverviewDTO {
    private BigDecimal totalExpensesThisMonth;
    private BigDecimal totalExpensesLastMonth;
    private BigDecimal totalBudget;
    private BigDecimal remainingBudget;
    private Integer expenseCountThisMonth;
    private List<CategoryTotalDTO> topCategories;
    private List<ExpenseDTO> recentExpenses;
    private List<BudgetDTO> activeBudgets;
    private List<GoalDTO> activeGoals;
    private BigDecimal averageDailySpending;
}

