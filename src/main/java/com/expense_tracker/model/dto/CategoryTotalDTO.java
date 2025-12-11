package com.expense_tracker.model.dto;

import com.expense_tracker.model.Category;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class CategoryTotalDTO {
    private Category category;
    private BigDecimal totalAmount;
}