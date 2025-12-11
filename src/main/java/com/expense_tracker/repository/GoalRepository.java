package com.expense_tracker.repository;

import com.expense_tracker.model.Goal;
import com.expense_tracker.model.GoalStatus;
import com.expense_tracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GoalRepository extends JpaRepository<Goal, Long> {
    
    List<Goal> findByUser(User user);
    
    List<Goal> findByUserAndStatus(User user, GoalStatus status);
    
    List<Goal> findByUserOrderByTargetDateAsc(User user);
}

