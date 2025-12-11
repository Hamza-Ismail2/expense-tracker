package com.expense_tracker.model.dto;

import com.expense_tracker.model.SplitType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SplitExpenseDTO {
    private Long id;
    private Long expenseId;
    private BigDecimal totalAmount;
    private SplitType splitType;
    private Long paidByUserId;
    private boolean settled;
    private List<SplitParticipantDTO> participants;
}

