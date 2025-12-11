package com.expense_tracker.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "split_expenses")
public class SplitExpense extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expense_id")
    private Expense expense;
    
    private BigDecimal totalAmount;
    
    @Enumerated(EnumType.STRING)
    private SplitType splitType; // EQUAL, PERCENTAGE, EXACT_AMOUNT
    
    @OneToMany(mappedBy = "splitExpense", cascade = CascadeType.ALL)
    private List<SplitParticipant> participants;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paid_by_user_id")
    private User paidBy;
    
    private boolean settled = false;
}

