package com.expense_tracker.model.dto;

import com.expense_tracker.model.PaymentMethodType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMethodDTO {
    private Long id;
    private String name;
    private PaymentMethodType type;
    private String lastFourDigits;
    private String icon;
    private String color;
    private BigDecimal creditLimit;
    private BigDecimal currentBalance;
    private Boolean isDefault;
    private Boolean active;
}

