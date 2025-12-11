package com.expense_tracker.service;

import com.expense_tracker.model.Budget;
import com.expense_tracker.model.Expense;
import com.expense_tracker.model.RecurringExpense;
import com.expense_tracker.model.User;
import com.expense_tracker.model.dto.*;
import com.expense_tracker.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {
    
    private final UserRepository userRepository;
    private final ExpenseRepository expenseRepository;
    private final BudgetRepository budgetRepository;
    private final RecurringExpenseRepository recurringExpenseRepository;
    private final GoalRepository goalRepository;
    
    public DashboardOverviewDTO getOverview(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        LocalDate now = LocalDate.now();
        LocalDate startOfMonth = now.withDayOfMonth(1);
        LocalDate endOfMonth = now.withDayOfMonth(now.lengthOfMonth());
        
        List<Expense> monthlyExpenses = expenseRepository.findByUserAndDateBetween(
                user, startOfMonth, endOfMonth);
        
        BigDecimal totalSpent = monthlyExpenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        int transactionCount = monthlyExpenses.size();
        
        BigDecimal totalBudget = budgetRepository.findByUser(user).stream()
                .map(Budget::getLimitAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal remainingBudget = totalBudget.subtract(totalSpent);
        
        return DashboardOverviewDTO.builder()
                .totalExpensesThisMonth(totalSpent)
                .totalBudget(totalBudget)
                .remainingBudget(remainingBudget)
                .expenseCountThisMonth(transactionCount)
                .build();
    }
    
    public List<ExpenseDTO> getRecentTransactions(int limit, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return expenseRepository.findByUser(user).stream()
                .sorted((e1, e2) -> e2.getDate().compareTo(e1.getDate()))
                .limit(limit)
                .map(this::mapExpenseToDTO)
                .collect(Collectors.toList());
    }
    
    public QuickStatsDTO getQuickStats(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        LocalDate now = LocalDate.now();
        LocalDate startOfMonth = now.withDayOfMonth(1);
        
        List<Expense> monthlyExpenses = expenseRepository.findByUserAndDateBetween(
                user, startOfMonth, now);
        
        BigDecimal monthSpending = monthlyExpenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        int budgetsExceeded = 0;
        int goalsAchieved = (int) goalRepository.findByUser(user).stream()
                .filter(g -> g.getStatus() == com.expense_tracker.model.GoalStatus.COMPLETED)
                .count();
        
        return QuickStatsDTO.builder()
                .monthSpending(monthSpending)
                .budgetsExceeded(budgetsExceeded)
                .goalsAchieved(goalsAchieved)
                .build();
    }
    
    public List<RecurringExpenseDTO> getUpcomingBills(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return recurringExpenseRepository.findByUserAndActiveTrue(user).stream()
                .map(this::mapRecurringExpenseToDTO)
                .collect(Collectors.toList());
    }
    
    private ExpenseDTO mapExpenseToDTO(Expense expense) {
        ExpenseDTO dto = new ExpenseDTO();
        dto.setId(expense.getId());
        dto.setDescription(expense.getDescription());
        dto.setAmount(expense.getAmount());
        dto.setCategory(expense.getCategory());
        dto.setDate(expense.getDate());
        return dto;
    }
    
    private RecurringExpenseDTO mapRecurringExpenseToDTO(RecurringExpense expense) {
        return RecurringExpenseDTO.builder()
                .id(expense.getId())
                .description(expense.getDescription())
                .amount(expense.getAmount())
                .frequency(expense.getFrequency())
                .startDate(expense.getStartDate())
                .active(expense.isActive())
                .build();
    }
}
