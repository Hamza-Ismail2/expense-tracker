package com.expense_tracker.model.dto;

import com.expense_tracker.model.Category;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ExpenseDTO {
    private Long id;
    private String description;
    private BigDecimal amount;
    private LocalDate date;
    private Category category;
    private java.util.List<Long> tagIds; // Tag IDs to associate with expense
    private java.util.List<com.expense_tracker.model.dto.TagDTO> tags; // Full tag details (for responses)
}