package com.expense_tracker.repository;

import com.expense_tracker.model.RecurringExpense;
import com.expense_tracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RecurringExpenseRepository extends JpaRepository<RecurringExpense, Long> {
    
    List<RecurringExpense> findByUserAndActiveTrue(User user);
    
    List<RecurringExpense> findByUser(User user);
    
    @Query("SELECT r FROM RecurringExpense r WHERE r.user = ?1 AND r.nextOccurrence <= ?2 AND r.active = true")
    List<RecurringExpense> findDueRecurringExpenses(User user, LocalDate date);
    
    List<RecurringExpense> findByUserAndActiveTrueOrderByNextOccurrenceAsc(User user);
}

