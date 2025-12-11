package com.expense_tracker.repository;

import com.expense_tracker.model.SplitParticipant;
import com.expense_tracker.model.SplitExpense;
import com.expense_tracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SplitParticipantRepository extends JpaRepository<SplitParticipant, Long> {
    
    List<SplitParticipant> findBySplitExpense(SplitExpense splitExpense);
    
    List<SplitParticipant> findByUserAndSettledFalse(User user);
}

