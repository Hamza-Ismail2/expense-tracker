package com.expense_tracker.model.dto;

import com.expense_tracker.model.Category;
import com.expense_tracker.model.RecurrenceFrequency;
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
public class RecurringExpenseDTO {
    private Long id;
    private String description;
    private BigDecimal amount;
    private Category category;
    private RecurrenceFrequency frequency;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate nextOccurrence;
    private Boolean active;
    private Long paymentMethodId;
    private Long merchantId;
}

