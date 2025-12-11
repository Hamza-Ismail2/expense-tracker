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
public class ComparisonDTO {
    private String period1Label;
    private String period2Label;
    private BigDecimal period1Amount;
    private BigDecimal period2Amount;
    private BigDecimal difference;
    private BigDecimal percentageChange;
    private boolean increased;
}

