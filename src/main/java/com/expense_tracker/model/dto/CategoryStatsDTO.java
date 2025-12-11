package com.expense_tracker.model.dto;

import com.expense_tracker.model.Category;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryStatsDTO {
    private Category category;
    private BigDecimal totalSpent;
    private Integer transactionCount;
    private BigDecimal averageTransaction;
    private BigDecimal percentage;
    private BigDecimal budgetLimit;
    private BigDecimal remaining;
}

