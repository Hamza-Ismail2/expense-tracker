package com.expense_tracker.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "budgets")
public class Budget extends BaseEntity {
    
    private String name; // e.g., "Monthly Food Budget"
    
    @Enumerated(EnumType.STRING)
    private Category category;

    private BigDecimal limitAmount;
    private BigDecimal spentAmount = BigDecimal.ZERO;
    
    @Enumerated(EnumType.STRING)
    private BudgetPeriod period = BudgetPeriod.MONTHLY; // WEEKLY, MONTHLY, QUARTERLY, YEARLY, CUSTOM
    
    private LocalDate startDate;
    private LocalDate endDate;
    
    private boolean alertEnabled = true;
    private Integer alertThreshold = 80; // Alert at 80% of limit
    private boolean exceeded = false;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}