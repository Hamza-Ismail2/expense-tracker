package com.expense_tracker.model.dto;

import com.expense_tracker.model.Category;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ExpenseUpdateRequest {
    private String description;
    private BigDecimal amount;
    private LocalDate date;
    private Category category;
    private java.util.List<Long> tagIds; // Tag IDs to associate with expense
}