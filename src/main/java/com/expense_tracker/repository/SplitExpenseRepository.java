package com.expense_tracker.repository;

import com.expense_tracker.model.SplitExpense;
import com.expense_tracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SplitExpenseRepository extends JpaRepository<SplitExpense, Long> {
    
    List<SplitExpense> findByPaidBy(User user);
    
    @Query("SELECT s FROM SplitExpense s JOIN s.participants p WHERE p.user = ?1")
    List<SplitExpense> findByParticipant(User user);
    
    List<SplitExpense> findByPaidByAndSettledFalse(User user);
}

