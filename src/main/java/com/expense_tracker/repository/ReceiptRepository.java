package com.expense_tracker.repository;

import com.expense_tracker.model.Expense;
import com.expense_tracker.model.Receipt;
import com.expense_tracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReceiptRepository extends JpaRepository<Receipt, Long> {
    
    List<Receipt> findByExpense(Expense expense);
    
    List<Receipt> findByUser(User user);
}
