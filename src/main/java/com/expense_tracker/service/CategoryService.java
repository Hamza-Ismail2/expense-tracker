package com.expense_tracker.service;

import com.expense_tracker.model.Category;
import com.expense_tracker.model.CategoryCustomization;
import com.expense_tracker.model.Expense;
import com.expense_tracker.model.User;
import com.expense_tracker.model.dto.CategoryDTO;
import com.expense_tracker.model.dto.CategoryStatsDTO;
import com.expense_tracker.model.dto.ExpenseDTO;
import com.expense_tracker.repository.CategoryCustomizationRepository;
import com.expense_tracker.repository.ExpenseRepository;
import com.expense_tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private final CategoryCustomizationRepository customizationRepository;
    
    /**
     * Get all categories with user customizations applied
     */
    public List<CategoryDTO> getAllCategories() {
        return Arrays.stream(Category.values())
                .map(cat -> CategoryDTO.builder()
                        .name(cat.name())
                        .description(getDefaultDescription(cat))
                        .build())
                .collect(Collectors.toList());
    }
    
    /**
     * Get all categories with user-specific customizations
     */
    public List<CategoryDTO> getAllCategoriesForUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return Arrays.stream(Category.values())
                .map(cat -> {
                    CategoryDTO dto = CategoryDTO.builder()
                            .name(cat.name())
                            .description(getDefaultDescription(cat))
                            .build();
                    
                    // Apply user customizations if they exist
                    customizationRepository.findByUserAndCategory(user, cat)
                            .ifPresent(custom -> {
                                if (custom.getDisplayName() != null) {
                                    dto.setName(custom.getDisplayName());
                                }
                                if (custom.getIcon() != null) {
                                    dto.setIcon(custom.getIcon());
                                }
                                if (custom.getColor() != null) {
                                    dto.setColor(custom.getColor());
                                }
                                if (custom.getDescription() != null) {
                                    dto.setDescription(custom.getDescription());
                                }
                            });
                    
                    return dto;
                })
                .collect(Collectors.toList());
    }
    
    /**
     * Get a specific category by its enum value
     */
    public CategoryDTO getCategoryByName(Category category) {
        return CategoryDTO.builder()
                .name(category.name())
                .description(getDefaultDescription(category))
                .build();
    }
    
    /**
     * Customize a category display name and properties for the current user
     */
    @Transactional
    public CategoryDTO customizeCategory(Category category, CategoryDTO dto, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        CategoryCustomization customization = customizationRepository
                .findByUserAndCategory(user, category)
                .orElse(CategoryCustomization.builder()
                        .user(user)
                        .category(category)
                        .build());
        
        if (dto.getName() != null) {
            customization.setDisplayName(dto.getName());
        }
        if (dto.getIcon() != null) {
            customization.setIcon(dto.getIcon());
        }
        if (dto.getColor() != null) {
            customization.setColor(dto.getColor());
        }
        if (dto.getDescription() != null) {
            customization.setDescription(dto.getDescription());
        }
        
        customizationRepository.save(customization);
        
        return CategoryDTO.builder()
                .name(customization.getDisplayName() != null ? customization.getDisplayName() : category.name())
                .icon(customization.getIcon())
                .color(customization.getColor())
                .description(customization.getDescription() != null ? customization.getDescription() : getDefaultDescription(category))
                .build();
    }
    
    /**
     * Reset category customization to default
     */
    @Transactional
    public void resetCategoryCustomization(Category category, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        customizationRepository.findByUserAndCategory(user, category)
                .ifPresent(customizationRepository::delete);
    }
    
    /**
     * Get default description for each category
     */
    private String getDefaultDescription(Category category) {
        return switch (category) {
            case FOOD -> "Food, groceries, dining out, and beverages";
            case TRANSPORT -> "Transportation, fuel, parking, and vehicle maintenance";
            case ENTERTAINMENT -> "Movies, games, subscriptions, and leisure activities";
            case UTILITIES -> "Electricity, water, internet, and phone bills";
            case HEALTH -> "Medical expenses, insurance, and wellness";
            case EDUCATION -> "Courses, books, tuition, and learning materials";
            case OTHER -> "Miscellaneous expenses that don't fit other categories";
        };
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
