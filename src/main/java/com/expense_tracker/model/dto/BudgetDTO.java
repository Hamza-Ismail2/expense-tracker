package com.expense_tracker.model.dto;

import com.expense_tracker.model.BudgetPeriod;
import com.expense_tracker.model.Category;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BudgetDTO {
    private Long id;
    private String name;
    private Category category;
    private BigDecimal limitAmount;
    private BigDecimal spentAmount;
    private BudgetPeriod period;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean alertEnabled;
    private Integer alertThreshold;
    private Boolean exceeded;
    private BigDecimal remainingAmount;
    private BigDecimal progressPercentage;
}

