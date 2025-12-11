package com.expense_tracker.repository;

import com.expense_tracker.model.Category;
import com.expense_tracker.model.Expense;
import com.expense_tracker.model.User;
import com.expense_tracker.model.dto.CategoryTotalDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    // Derived Query Methods
    List<Expense> findByCategory(Category category);
    
    List<Expense> findByUser(User user);
    
    Page<Expense> findByUser(User user, Pageable pageable);
    
    List<Expense> findByUserOrderByAmountDesc(User user);
    
    List<Expense> findByUserAndCategory(User user, Category category);
    
    List<Expense> findByUserAndCategoryAndDateBetween(User user, Category category, LocalDate startDate, LocalDate endDate);
    
    List<Expense> findByMerchant(com.expense_tracker.model.Merchant merchant);
    
    List<Expense> findByPaymentMethod(com.expense_tracker.model.PaymentMethod paymentMethod);

    // Custom JPQL Queries
    @Query("SELECT e FROM Expense e WHERE e.amount > :amount")
    List<Expense> findExpensiveExpenses(@Param("amount") BigDecimal amount);

    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.user = :user AND e.category = :category")
    BigDecimal sumAmountByUserAndCategory(@Param("user") User user, @Param("category") Category category);

    @Query("SELECT new com.expense_tracker.model.dto.CategoryTotalDTO(e.category, SUM(e.amount)) " +
           "FROM Expense e WHERE e.user = :user GROUP BY e.category")
    List<CategoryTotalDTO> countTotalByCategory(@Param("user") User user);

    List<Expense> findByUserAndDateBetween(User user, LocalDate startDate, LocalDate endDate);

    List<Expense> findTop5ByUserOrderByAmountDesc(User user);
}