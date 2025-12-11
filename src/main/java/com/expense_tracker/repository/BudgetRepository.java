package com.expense_tracker.repository;

import com.expense_tracker.model.Budget;
import com.expense_tracker.model.Category;
import com.expense_tracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {
    Optional<Budget> findByUserAndCategory(User user, Category category);
    
    List<Budget> findByUser(User user);
}
