package com.expense_tracker.service;

import com.expense_tracker.model.Category;
import com.expense_tracker.model.Expense;
import com.expense_tracker.model.User;
import com.expense_tracker.model.dto.*;
import com.expense_tracker.repository.ExpenseRepository;
import com.expense_tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {
    
    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    
    public AnalyticsSummaryDTO getSummary(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        LocalDate now = LocalDate.now();
        LocalDate startOfMonth = now.withDayOfMonth(1);
        
        List<Expense> monthlyExpenses = expenseRepository.findByUserAndDateBetween(
                user, startOfMonth, now);
        
        BigDecimal totalExpenses = monthlyExpenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Integer transactionCount = monthlyExpenses.size();
        
        BigDecimal averageExpense = transactionCount > 0
                ? totalExpenses.divide(BigDecimal.valueOf(transactionCount), 2, BigDecimal.ROUND_HALF_UP)
                : BigDecimal.ZERO;
        
        // Calculate highest and lowest expenses
        BigDecimal highestExpense = monthlyExpenses.stream()
                .map(Expense::getAmount)
                .max(BigDecimal::compareTo)
                .orElse(null);
        
        BigDecimal lowestExpense = monthlyExpenses.stream()
                .map(Expense::getAmount)
                .min(BigDecimal::compareTo)
                .orElse(null);
        
        // Calculate category breakdown
        Map<String, BigDecimal> categoryBreakdown = monthlyExpenses.stream()
                .filter(e -> e.getCategory() != null)
                .collect(Collectors.groupingBy(
                        e -> e.getCategory().name(),
                        Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)
                ));
        
        // Calculate monthly trend for last 6 months
        LocalDate sixMonthsAgo = now.minusMonths(6);
        List<Expense> trendExpenses = expenseRepository.findByUserAndDateBetween(user, sixMonthsAgo, now);
        
        Map<String, BigDecimal> monthlyTrend = trendExpenses.stream()
                .collect(Collectors.groupingBy(
                        e -> YearMonth.from(e.getDate()).toString(),
                        Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)
                ));
        
        return AnalyticsSummaryDTO.builder()
                .totalExpenses(totalExpenses)
                .transactionCount(transactionCount)
                .averageExpense(averageExpense)
                .highestExpense(highestExpense)
                .lowestExpense(lowestExpense)
                .categoryBreakdown(categoryBreakdown)
                .monthlyTrend(monthlyTrend)
                .build();
    }
    
    public List<CategoryStatsDTO> getCategoryBreakdown(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        LocalDate now = LocalDate.now();
        LocalDate startOfMonth = now.withDayOfMonth(1);
        
        List<Expense> monthlyExpenses = expenseRepository.findByUserAndDateBetween(
                user, startOfMonth, now);
        
        BigDecimal totalSpent = monthlyExpenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Map<Category, List<Expense>> byCategory = monthlyExpenses.stream()
                .filter(e -> e.getCategory() != null)
                .collect(Collectors.groupingBy(Expense::getCategory));
        
        return byCategory.entrySet().stream()
                .map(entry -> {
                    Category category = entry.getKey();
                    List<Expense> expenses = entry.getValue();
                    
                    BigDecimal categoryTotal = expenses.stream()
                            .map(Expense::getAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    
                    BigDecimal percentage = totalSpent.compareTo(BigDecimal.ZERO) > 0
                            ? categoryTotal.divide(totalSpent, 4, BigDecimal.ROUND_HALF_UP)
                                    .multiply(BigDecimal.valueOf(100))
                            : BigDecimal.ZERO;
                    
                    BigDecimal average = expenses.isEmpty()
                            ? BigDecimal.ZERO
                            : categoryTotal.divide(BigDecimal.valueOf(expenses.size()), 2, BigDecimal.ROUND_HALF_UP);
                    
                    return CategoryStatsDTO.builder()
                            .category(category)
                            .totalSpent(categoryTotal)
                            .transactionCount(expenses.size())
                            .averageTransaction(average)
                            .percentage(percentage)
                            .build();
                })
                .sorted((a, b) -> b.getTotalSpent().compareTo(a.getTotalSpent()))
                .collect(Collectors.toList());
    }
    
    public List<TrendDTO> getTrends(String period, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = switch(period.toLowerCase()) {
            case "week" -> endDate.minusWeeks(4);
            case "year" -> endDate.minusYears(1);
            default -> endDate.minusMonths(6);
        };
        
        List<Expense> expenses = expenseRepository.findByUserAndDateBetween(user, startDate, endDate);
        
        Map<YearMonth, BigDecimal> monthlyTotals = expenses.stream()
                .collect(Collectors.groupingBy(
                        e -> YearMonth.from(e.getDate()),
                        Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)
                ));
        
        return monthlyTotals.entrySet().stream()
                .map(entry -> TrendDTO.builder()
                        .period(entry.getKey().toString())
                        .amount(entry.getValue())
                        .count((int) expenses.stream()
                                .filter(e -> YearMonth.from(e.getDate()).equals(entry.getKey()))
                                .count())
                        .build())
                .sorted(Comparator.comparing(TrendDTO::getPeriod))
                .collect(Collectors.toList());
    }
    
    public MonthlyBreakdownDTO getMonthlyBreakdown(int month, int year, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
        
        List<Expense> expenses = expenseRepository.findByUserAndDateBetween(user, startDate, endDate);
        
        BigDecimal totalExpenses = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Calculate category breakdown
        Map<Category, BigDecimal> categoryMap = expenses.stream()
                .filter(e -> e.getCategory() != null)
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)
                ));
        
        List<CategoryTotalDTO> categoryBreakdown = categoryMap.entrySet().stream()
                .map(entry -> new CategoryTotalDTO(entry.getKey(), entry.getValue()))
                .sorted((a, b) -> b.getTotalAmount().compareTo(a.getTotalAmount()))
                .collect(Collectors.toList());
        
        return MonthlyBreakdownDTO.builder()
                .month(Month.of(month).name())
                .year(year)
                .totalExpenses(totalExpenses)
                .totalIncome(BigDecimal.ZERO) // Income tracking not implemented yet
                .savings(BigDecimal.ZERO.subtract(totalExpenses)) // Negative of expenses
                .categoryBreakdown(categoryBreakdown)
                .transactionCount(expenses.size())
                .build();
    }
    
    public MonthlyBreakdownDTO getYearlyBreakdown(int year, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = LocalDate.of(year, 12, 31);
        
        List<Expense> expenses = expenseRepository.findByUserAndDateBetween(user, startDate, endDate);
        
        BigDecimal totalExpenses = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Calculate category breakdown
        Map<Category, BigDecimal> categoryMap = expenses.stream()
                .filter(e -> e.getCategory() != null)
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)
                ));
        
        List<CategoryTotalDTO> categoryBreakdown = categoryMap.entrySet().stream()
                .map(entry -> new CategoryTotalDTO(entry.getKey(), entry.getValue()))
                .sorted((a, b) -> b.getTotalAmount().compareTo(a.getTotalAmount()))
                .collect(Collectors.toList());
        
        return MonthlyBreakdownDTO.builder()
                .month(null) // Null for yearly breakdown
                .year(year)
                .totalExpenses(totalExpenses)
                .totalIncome(BigDecimal.ZERO) // Income tracking not implemented yet
                .savings(BigDecimal.ZERO.subtract(totalExpenses)) // Negative of expenses
                .categoryBreakdown(categoryBreakdown)
                .transactionCount(expenses.size())
                .build();
    }
    
    public ComparisonDTO compareExpenses(LocalDate startDate1, LocalDate endDate1,
                                         LocalDate startDate2, LocalDate endDate2, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Expense> period1Expenses = expenseRepository.findByUserAndDateBetween(user, startDate1, endDate1);
        List<Expense> period2Expenses = expenseRepository.findByUserAndDateBetween(user, startDate2, endDate2);
        
        BigDecimal period1Amount = period1Expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal period2Amount = period2Expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal difference = period2Amount.subtract(period1Amount);
        
        BigDecimal percentageChange = period1Amount.compareTo(BigDecimal.ZERO) > 0
                ? difference.divide(period1Amount, 4, BigDecimal.ROUND_HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;
        
        return ComparisonDTO.builder()
                .period1Amount(period1Amount)
                .period2Amount(period2Amount)
                .difference(difference)
                .percentageChange(percentageChange)
                .increased(difference.compareTo(BigDecimal.ZERO) > 0)
                .build();
    }
    
    public ForecastDTO getForecast(String period, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        LocalDate now = LocalDate.now();
        LocalDate startDate = now.minusMonths(3);
        
        List<Expense> historicalExpenses = expenseRepository.findByUserAndDateBetween(user, startDate, now);
        
        BigDecimal historicalAverage = historicalExpenses.isEmpty()
                ? BigDecimal.ZERO
                : historicalExpenses.stream()
                        .map(Expense::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .divide(BigDecimal.valueOf(3), 2, BigDecimal.ROUND_HALF_UP);
        
        BigDecimal predictedAmount = historicalAverage;
        if ("month".equalsIgnoreCase(period)) {
            predictedAmount = historicalAverage;
        } else if ("quarter".equalsIgnoreCase(period)) {
            predictedAmount = historicalAverage.multiply(BigDecimal.valueOf(3));
        }
        
        return ForecastDTO.builder()
                .period(period)
                .predictedAmount(predictedAmount)
                .confidence(BigDecimal.valueOf(75.0))
                .build();
    }
    
    public List<ExpenseDTO> getTopExpenses(int limit, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return expenseRepository.findByUserOrderByAmountDesc(user).stream()
                .limit(limit)
                .map(this::mapExpenseToDTO)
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
}
