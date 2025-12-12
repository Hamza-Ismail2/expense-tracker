package com.expense_tracker.service;

import com.expense_tracker.model.Budget;
import com.expense_tracker.model.BudgetPeriod;
import com.expense_tracker.model.Category;
import com.expense_tracker.model.Expense;
import com.expense_tracker.model.User;
import com.expense_tracker.model.dto.BudgetDTO;
import com.expense_tracker.model.dto.BudgetProgressDTO;
import com.expense_tracker.repository.BudgetRepository;
import com.expense_tracker.repository.ExpenseRepository;
import com.expense_tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BudgetService {
    
    private final BudgetRepository budgetRepository;
    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public BudgetDTO createBudget(BudgetDTO dto, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Budget budget = Budget.builder()
                .name(dto.getName())
                .limitAmount(dto.getLimitAmount())
                .category(dto.getCategory())
                .period(dto.getPeriod() != null ? dto.getPeriod() : BudgetPeriod.MONTHLY)
                .alertThreshold(dto.getAlertThreshold() != null ? dto.getAlertThreshold() : 80)
                .alertEnabled(true)
                .exceeded(false)
                .user(user)
                .build();
        
        Budget saved = budgetRepository.save(budget);
        return mapToDTO(saved);
    }
    
    public List<BudgetDTO> getAllBudgets(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return budgetRepository.findByUser(user).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    public BudgetDTO getBudgetById(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Budget not found"));
        
        if (!budget.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        return mapToDTO(budget);
    }
    
    @Transactional
    public BudgetDTO updateBudget(Long id, BudgetDTO dto, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Budget not found"));
        
        if (!budget.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        if (dto.getName() != null) budget.setName(dto.getName());
        if (dto.getLimitAmount() != null) budget.setLimitAmount(dto.getLimitAmount());
        if (dto.getCategory() != null) budget.setCategory(dto.getCategory());
        if (dto.getPeriod() != null) budget.setPeriod(dto.getPeriod());
        if (dto.getAlertThreshold() != null) budget.setAlertThreshold(dto.getAlertThreshold());
        if (dto.getAlertEnabled() != null) budget.setAlertEnabled(dto.getAlertEnabled());
        
        Budget updated = budgetRepository.save(budget);
        return mapToDTO(updated);
    }
    
    @Transactional
    public void deleteBudget(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Budget not found"));
        
        if (!budget.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        budgetRepository.delete(budget);
    }
    
    public BudgetProgressDTO getBudgetProgress(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Budget not found"));
        
        if (!budget.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        LocalDate now = LocalDate.now();
        LocalDate startDate = calculatePeriodStart(budget.getPeriod(), now);
        LocalDate endDate = calculatePeriodEnd(budget.getPeriod(), now);
        
        BigDecimal spent = expenseRepository.findByUserAndCategoryAndDateBetween(
                user, budget.getCategory(), startDate, endDate).stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal remaining = budget.getLimitAmount().subtract(spent);
        BigDecimal percentage = budget.getLimitAmount().compareTo(BigDecimal.ZERO) > 0
                ? spent.divide(budget.getLimitAmount(), 4, BigDecimal.ROUND_HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;
        
        boolean exceeded = spent.compareTo(budget.getLimitAmount()) > 0;
        boolean alertTriggered = percentage.compareTo(BigDecimal.valueOf(budget.getAlertThreshold())) >= 0;
        
        return BudgetProgressDTO.builder()
                .budgetId(budget.getId())
                .budgetName(budget.getName())
                .limitAmount(budget.getLimitAmount())
                .spentAmount(spent)
                .remainingAmount(remaining)
                .progressPercentage(percentage)
                .exceeded(exceeded)
                .alertTriggered(alertTriggered)
                .endDate(endDate)
                .build();
    }
    
    public BudgetDTO getBudgetByCategory(Category category, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Budget budget = budgetRepository.findByUserAndCategory(user, category)
                .orElse(null);
        
        return budget != null ? mapToDTO(budget) : null;
    }
    
    public List<BudgetDTO> getCurrentMonthBudgets(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return budgetRepository.findByUser(user).stream()
                .filter(b -> b.getPeriod() == BudgetPeriod.MONTHLY)
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    public List<String> getBudgetAlerts(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Budget not found"));
        
        if (!budget.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        List<String> alerts = new ArrayList<>();
        
        LocalDate now = LocalDate.now();
        LocalDate startDate = calculatePeriodStart(budget.getPeriod(), now);
        LocalDate endDate = calculatePeriodEnd(budget.getPeriod(), now);
        
        BigDecimal spent = expenseRepository.findByUserAndCategoryAndDateBetween(
                user, budget.getCategory(), startDate, endDate).stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal percentage = budget.getLimitAmount().compareTo(BigDecimal.ZERO) > 0
                ? spent.divide(budget.getLimitAmount(), 2, BigDecimal.ROUND_HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;
        
        if (percentage.compareTo(BigDecimal.valueOf(100)) >= 0) {
            alerts.add("Budget exceeded! You've spent " + percentage.intValue() + "% of your budget.");
        } else if (percentage.compareTo(BigDecimal.valueOf(budget.getAlertThreshold())) >= 0) {
            alerts.add("Warning: You've reached " + percentage.intValue() + "% of your budget.");
        }
        
        return alerts;
    }
    
    private BudgetDTO mapToDTO(Budget budget) {
        // Calculate spent amount dynamically based on current period
        LocalDate now = LocalDate.now();
        LocalDate startDate = calculatePeriodStart(budget.getPeriod(), now);
        LocalDate endDate = calculatePeriodEnd(budget.getPeriod(), now);
        
        BigDecimal spent = expenseRepository.findByUserAndCategoryAndDateBetween(
                budget.getUser(), budget.getCategory(), startDate, endDate).stream()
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
                .startDate(startDate)
                .endDate(endDate)
                .alertEnabled(budget.isAlertEnabled())
                .alertThreshold(budget.getAlertThreshold())
                .exceeded(exceeded)
                .build();
    }
    
    private LocalDate calculatePeriodStart(BudgetPeriod period, LocalDate date) {
        return switch (period) {
            case WEEKLY -> date.minusDays(date.getDayOfWeek().getValue() - 1);
            case MONTHLY -> date.withDayOfMonth(1);
            case QUARTERLY -> date.withDayOfMonth(1).minusMonths((date.getMonthValue() - 1) % 3);
            case YEARLY -> date.withDayOfYear(1);
            case CUSTOM -> date.withDayOfMonth(1); // Default to monthly for custom
        };
    }
    
    private LocalDate calculatePeriodEnd(BudgetPeriod period, LocalDate date) {
        return switch (period) {
            case WEEKLY -> date.plusDays(7 - date.getDayOfWeek().getValue());
            case MONTHLY -> date.withDayOfMonth(date.lengthOfMonth());
            case QUARTERLY -> {
                LocalDate start = date.withDayOfMonth(1).minusMonths((date.getMonthValue() - 1) % 3);
                yield start.plusMonths(3).minusDays(1);
            }
            case YEARLY -> date.withDayOfYear(date.lengthOfYear());
            case CUSTOM -> date.withDayOfMonth(date.lengthOfMonth()); // Default to monthly for custom
        };
    }
}
