package com.expense_tracker.model.dto;

import com.expense_tracker.model.Category;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantDTO {
    private Long id;
    private String name;
    private Category category;
    private String logo;
    private String website;
    private String address;
}

