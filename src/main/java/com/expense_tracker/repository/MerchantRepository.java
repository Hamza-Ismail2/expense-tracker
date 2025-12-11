package com.expense_tracker.repository;

import com.expense_tracker.model.Merchant;
import com.expense_tracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MerchantRepository extends JpaRepository<Merchant, Long> {
    
    List<Merchant> findByUser(User user);
    
    List<Merchant> findByUserAndNameContainingIgnoreCase(User user, String name);
    
    @Query("SELECT m, COUNT(e) as expenseCount FROM Merchant m " +
           "LEFT JOIN Expense e ON e.merchant = m " +
           "WHERE m.user = ?1 " +
           "GROUP BY m " +
           "ORDER BY expenseCount DESC")
    List<Merchant> findFrequentMerchants(User user);
}

