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
public class ForecastDTO {
    private String period;
    private BigDecimal predictedAmount;
    private BigDecimal minEstimate;
    private BigDecimal maxEstimate;
    private BigDecimal confidence;
    private List<TrendDTO> historicalData;
}

