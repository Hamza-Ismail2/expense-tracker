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
@Table(name = "goals")
public class Goal extends BaseEntity {

    private String name; // e.g., "Emergency Fund", "Vacation"
    private String description;
    
    private BigDecimal targetAmount;
    private BigDecimal currentAmount = BigDecimal.ZERO;
    
    private LocalDate targetDate;
    private LocalDate startDate;
    
    @Enumerated(EnumType.STRING)
    private GoalStatus status = GoalStatus.IN_PROGRESS;
    
    private String icon;
    private String color;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}

