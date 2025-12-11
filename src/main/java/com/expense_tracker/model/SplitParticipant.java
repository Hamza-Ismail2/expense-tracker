package com.expense_tracker.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "split_participants")
public class SplitParticipant extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "split_expense_id")
    private SplitExpense splitExpense;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    
    private String email; // For non-registered users
    private String name;  // For non-registered users
    
    private BigDecimal amount; // Amount owed by this participant
    private BigDecimal percentage; // Percentage share
    private Integer shares; // Number of shares
    
    private boolean settled = false;
}

