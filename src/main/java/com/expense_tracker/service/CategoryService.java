package com.expense_tracker.service;

import com.expense_tracker.model.Category;
import com.expense_tracker.model.Expense;
import com.expense_tracker.model.User;
import com.expense_tracker.model.dto.CategoryDTO;
import com.expense_tracker.model.dto.CategoryStatsDTO;
import com.expense_tracker.model.dto.ExpenseDTO;
import com.expense_tracker.repository.ExpenseRepository;
import com.expense_tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {
    
    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    
    public CategoryDTO createCategory(CategoryDTO dto) {
        return dto;
    }
    
    public List<CategoryDTO> getAllCategories() {
        return Arrays.stream(Category.values())
                .map(cat -> CategoryDTO.builder()
                        .name(cat.name())
                        .build())
                .collect(Collectors.toList());
    }
    
    public CategoryDTO getCategoryByName(Category category) {
        return CategoryDTO.builder()
                .name(category.name())
                .build();
    }
    
    public CategoryDTO updateCategory(Category category, CategoryDTO dto) {
        return dto;
    }
    
    public void deleteCategory(Category category) {
    }
    
    public List<ExpenseDTO> getExpensesByCategory(Category category, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return expenseRepository.findByUserAndCategory(user, category).stream()
                .map(this::mapExpenseToDTO)
                .collect(Collectors.toList());
    }
    
    public CategoryStatsDTO getCategoryStats(Category category, LocalDate startDate, LocalDate endDate, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        LocalDate start = startDate != null ? startDate : LocalDate.now().withDayOfMonth(1);
        LocalDate end = endDate != null ? endDate : LocalDate.now();
        
        List<Expense> expenses = expenseRepository.findByUserAndCategoryAndDateBetween(user, category, start, end);
        
        BigDecimal totalSpent = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal avgTransaction = expenses.isEmpty() 
                ? BigDecimal.ZERO 
                : totalSpent.divide(BigDecimal.valueOf(expenses.size()), 2, BigDecimal.ROUND_HALF_UP);
        
        return CategoryStatsDTO.builder()
                .category(category)
                .totalSpent(totalSpent)
                .transactionCount(expenses.size())
                .averageTransaction(avgTransaction)
                .build();
    }
    
    public List<CategoryDTO> getDefaultCategories() {
        return getAllCategories();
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
