package com.expense_tracker.service;

import com.expense_tracker.model.*;
import com.expense_tracker.model.dto.*;
import com.expense_tracker.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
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
        
        // This month's expenses
        List<Expense> monthlyExpenses = expenseRepository.findByUserAndDateBetween(
                user, startOfMonth, endOfMonth);
        
        BigDecimal totalSpent = monthlyExpenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        int transactionCount = monthlyExpenses.size();
        
        // Last month's expenses
        LocalDate startOfLastMonth = startOfMonth.minusMonths(1);
        LocalDate endOfLastMonth = startOfLastMonth.withDayOfMonth(startOfLastMonth.lengthOfMonth());
        List<Expense> lastMonthExpenses = expenseRepository.findByUserAndDateBetween(
                user, startOfLastMonth, endOfLastMonth);
        
        BigDecimal totalLastMonth = lastMonthExpenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Budget calculations
        BigDecimal totalBudget = budgetRepository.findByUser(user).stream()
                .map(Budget::getLimitAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal remainingBudget = totalBudget.subtract(totalSpent);
        
        // Top categories
        Map<Category, BigDecimal> categoryMap = monthlyExpenses.stream()
                .filter(e -> e.getCategory() != null)
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)
                ));
        
        List<CategoryTotalDTO> topCategories = categoryMap.entrySet().stream()
                .map(entry -> new CategoryTotalDTO(entry.getKey(), entry.getValue()))
                .sorted((a, b) -> b.getTotalAmount().compareTo(a.getTotalAmount()))
                .limit(5)
                .collect(Collectors.toList());
        
        // Recent expenses (last 10)
        List<ExpenseDTO> recentExpenses = expenseRepository.findByUser(user).stream()
                .sorted((e1, e2) -> e2.getDate().compareTo(e1.getDate()))
                .limit(10)
                .map(this::mapExpenseToDTO)
                .collect(Collectors.toList());
        
        // Active budgets
        List<Budget> budgets = budgetRepository.findByUser(user);
        List<BudgetDTO> activeBudgets = budgets.stream()
                .map(this::mapBudgetToDTO)
                .collect(Collectors.toList());
        
        // Active goals
        List<Goal> goals = goalRepository.findByUser(user);
        List<GoalDTO> activeGoals = goals.stream()
                .filter(g -> g.getStatus() != GoalStatus.COMPLETED)
                .map(this::mapGoalToDTO)
                .collect(Collectors.toList());
        
        // Average daily spending
        int daysInMonth = now.getDayOfMonth();
        BigDecimal averageDailySpending = daysInMonth > 0
                ? totalSpent.divide(BigDecimal.valueOf(daysInMonth), 2, BigDecimal.ROUND_HALF_UP)
                : BigDecimal.ZERO;
        
        return DashboardOverviewDTO.builder()
                .totalExpensesThisMonth(totalSpent)
                .totalExpensesLastMonth(totalLastMonth)
                .totalBudget(totalBudget)
                .remainingBudget(remainingBudget)
                .expenseCountThisMonth(transactionCount)
                .topCategories(topCategories)
                .recentExpenses(recentExpenses)
                .activeBudgets(activeBudgets)
                .activeGoals(activeGoals)
                .averageDailySpending(averageDailySpending)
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
        LocalDate endOfMonth = now.withDayOfMonth(now.lengthOfMonth());
        LocalDate startOfWeek = now.minusDays(now.getDayOfWeek().getValue() - 1);
        LocalDate startOfYear = now.withDayOfYear(1);
        
        // Today's spending
        List<Expense> todayExpenses = expenseRepository.findByUserAndDateBetween(user, now, now);
        BigDecimal todaySpending = todayExpenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Week's spending
        List<Expense> weekExpenses = expenseRepository.findByUserAndDateBetween(user, startOfWeek, now);
        BigDecimal weekSpending = weekExpenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Month's spending
        List<Expense> monthlyExpenses = expenseRepository.findByUserAndDateBetween(user, startOfMonth, now);
        BigDecimal monthSpending = monthlyExpenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Year's spending
        List<Expense> yearExpenses = expenseRepository.findByUserAndDateBetween(user, startOfYear, now);
        BigDecimal yearSpending = yearExpenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Calculate budgets exceeded
        List<Budget> budgets = budgetRepository.findByUser(user);
        int budgetsExceeded = 0;
        for (Budget budget : budgets) {
            BigDecimal spent = expenseRepository.findByUserAndCategoryAndDateBetween(
                    user, budget.getCategory(), startOfMonth, endOfMonth).stream()
                    .map(Expense::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (spent.compareTo(budget.getLimitAmount()) > 0) {
                budgetsExceeded++;
            }
        }
        
        // Calculate goals achieved
        int goalsAchieved = (int) goalRepository.findByUser(user).stream()
                .filter(g -> g.getStatus() == com.expense_tracker.model.GoalStatus.COMPLETED)
                .count();
        
        // Calculate savings this month (negative since we don't have income tracking yet)
        BigDecimal savingsThisMonth = BigDecimal.ZERO.subtract(monthSpending);
        
        return QuickStatsDTO.builder()
                .todaySpending(todaySpending)
                .weekSpending(weekSpending)
                .monthSpending(monthSpending)
                .yearSpending(yearSpending)
                .budgetsExceeded(budgetsExceeded)
                .goalsAchieved(goalsAchieved)
                .savingsThisMonth(savingsThisMonth)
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
    
    private BudgetDTO mapBudgetToDTO(Budget budget) {
        LocalDate now = LocalDate.now();
        LocalDate startOfMonth = now.withDayOfMonth(1);
        LocalDate endOfMonth = now.withDayOfMonth(now.lengthOfMonth());
        
        BigDecimal spent = expenseRepository.findByUserAndCategoryAndDateBetween(
                budget.getUser(), budget.getCategory(), startOfMonth, endOfMonth).stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal remaining = budget.getLimitAmount().subtract(spent);
        BigDecimal percentage = budget.getLimitAmount().compareTo(BigDecimal.ZERO) > 0
                ? spent.divide(budget.getLimitAmount(), 4, BigDecimal.ROUND_HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;
        
        boolean exceeded = spent.compareTo(budget.getLimitAmount()) > 0;
        
        return BudgetDTO.builder()
                .id(budget.getId())
                .name(budget.getName())
                .limitAmount(budget.getLimitAmount())
                .spentAmount(spent)
                .remainingAmount(remaining)
                .progressPercentage(percentage)
                .category(budget.getCategory())
                .period(budget.getPeriod())
                .startDate(startOfMonth)
                .endDate(endOfMonth)
                .alertEnabled(budget.isAlertEnabled())
                .alertThreshold(budget.getAlertThreshold())
                .exceeded(exceeded)
                .build();
    }
    
    private GoalDTO mapGoalToDTO(Goal goal) {
        BigDecimal progress = goal.getTargetAmount().compareTo(BigDecimal.ZERO) > 0
                ? goal.getCurrentAmount().divide(goal.getTargetAmount(), 4, BigDecimal.ROUND_HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;
        
        return GoalDTO.builder()
                .id(goal.getId())
                .name(goal.getName())
                .description(goal.getDescription())
                .targetAmount(goal.getTargetAmount())
                .currentAmount(goal.getCurrentAmount())
                .targetDate(goal.getTargetDate())
                .startDate(goal.getStartDate())
                .status(goal.getStatus())
                .icon(goal.getIcon())
                .color(goal.getColor())
                .progressPercentage(progress)
                .build();
    }
}
