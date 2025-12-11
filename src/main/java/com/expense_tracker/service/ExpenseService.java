package com.expense_tracker.service;

import com.expense_tracker.exception.BudgetExceededException;
import com.expense_tracker.model.*;
import com.expense_tracker.model.dto.CategoryTotalDTO;
import com.expense_tracker.model.dto.ExpenseDTO;
import com.expense_tracker.model.dto.ExpenseUpdateRequest;
import com.expense_tracker.model.dto.TagDTO;
import com.expense_tracker.repository.BudgetRepository;
import com.expense_tracker.repository.ExpenseRepository;
import com.expense_tracker.repository.TagRepository;
import com.expense_tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;
    private final TagRepository tagRepository;
    private final NotificationService notificationService;
    
    private static final BigDecimal LARGE_EXPENSE_THRESHOLD = new BigDecimal("500.00");

    private ExpenseDTO mapToDTO(Expense expense) {
        List<TagDTO> tagDTOs = expense.getTags() != null 
                ? expense.getTags().stream()
                        .map(tag -> TagDTO.builder()
                                .id(tag.getId())
                                .name(tag.getName())
                                .color(tag.getColor())
                                .build())
                        .collect(Collectors.toList())
                : List.of();
        
        return ExpenseDTO.builder()
                .id(expense.getId())
                .description(expense.getDescription())
                .amount(expense.getAmount())
                .date(expense.getDate())
                .category(expense.getCategory())
                .tags(tagDTOs)
                .tagIds(tagDTOs.stream().map(TagDTO::getId).collect(Collectors.toList()))
                .build();
    }

    private Expense mapToEntity(ExpenseDTO dto, User user) {
        Set<Tag> tags = new HashSet<>();
        if (dto.getTagIds() != null && !dto.getTagIds().isEmpty()) {
            tags = dto.getTagIds().stream()
                    .map(tagId -> tagRepository.findById(tagId)
                            .orElseThrow(() -> new RuntimeException("Tag not found: " + tagId)))
                    .filter(tag -> tag.getUser().getId().equals(user.getId())) // Security: only user's tags
                    .collect(Collectors.toSet());
        }
        
        return Expense.builder()
                .description(dto.getDescription())
                .amount(dto.getAmount())
                .date(dto.getDate())
                .category(dto.getCategory())
                .user(user)
                .tags(tags)
                .build();
    }

    @Transactional(rollbackFor = Exception.class)
    public ExpenseDTO addExpense(ExpenseDTO dto) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Optional<Budget> budgetOpt = budgetRepository.findByUserAndCategory(user, dto.getCategory());
        
        if (budgetOpt.isPresent()) {
            Budget budget = budgetOpt.get();
            BigDecimal totalSpent = expenseRepository.sumAmountByUserAndCategory(user, dto.getCategory());
            
            if (totalSpent == null) totalSpent = BigDecimal.ZERO;
            
            BigDecimal newTotal = totalSpent.add(dto.getAmount());
            BigDecimal percentage = budget.getLimitAmount().compareTo(BigDecimal.ZERO) > 0
                    ? newTotal.divide(budget.getLimitAmount(), 4, BigDecimal.ROUND_HALF_UP)
                            .multiply(BigDecimal.valueOf(100))
                    : BigDecimal.ZERO;

            // Check if budget threshold reached (80% default)
            if (budget.isAlertEnabled() && percentage.compareTo(BigDecimal.valueOf(budget.getAlertThreshold())) >= 0 
                    && totalSpent.divide(budget.getLimitAmount(), 4, BigDecimal.ROUND_HALF_UP)
                            .multiply(BigDecimal.valueOf(100)).compareTo(BigDecimal.valueOf(budget.getAlertThreshold())) < 0) {
                notificationService.createNotification(
                    user,
                    "Budget Alert",
                    String.format("Your %s budget has reached %.0f%% (%.2f / %.2f)", 
                        budget.getCategory(), percentage, newTotal, budget.getLimitAmount()),
                    NotificationType.BUDGET_ALERT,
                    NotificationPriority.HIGH
                );
            }

            if (newTotal.compareTo(budget.getLimitAmount()) > 0) {
                notificationService.createNotification(
                    user,
                    "Budget Exceeded",
                    String.format("Your %s budget has been exceeded! Spent: %.2f, Limit: %.2f", 
                        budget.getCategory(), newTotal, budget.getLimitAmount()),
                    NotificationType.BUDGET_EXCEEDED,
                    NotificationPriority.URGENT
                );
                throw new BudgetExceededException("Budget exceeded for " + dto.getCategory());
            }
        }

        Expense expense = mapToEntity(dto, user);
        Expense saved = expenseRepository.save(expense);
        
        // Check for large expense
        if (dto.getAmount().compareTo(LARGE_EXPENSE_THRESHOLD) > 0) {
            notificationService.createNotification(
                user,
                "Large Expense Alert",
                String.format("Large expense recorded: %.2f for %s", dto.getAmount(), dto.getDescription()),
                NotificationType.LARGE_EXPENSE_ALERT,
                NotificationPriority.NORMAL
            );
        }
        
        return mapToDTO(saved);
    }

    @Transactional
    public ExpenseDTO updateExpense(Long id, ExpenseUpdateRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Expense expense = expenseRepository.findById(id)
                .filter(e -> e.getUser().getEmail().equals(email))
                .orElseThrow(() -> new RuntimeException("Expense not found or unauthorized"));

        if (request.getAmount() != null) expense.setAmount(request.getAmount());
        if (request.getDescription() != null) expense.setDescription(request.getDescription());
        if (request.getCategory() != null) expense.setCategory(request.getCategory());
        if (request.getDate() != null) expense.setDate(request.getDate());
        
        // Update tags if provided
        if (request.getTagIds() != null) {
            Set<Tag> tags = request.getTagIds().stream()
                    .map(tagId -> tagRepository.findById(tagId)
                            .orElseThrow(() -> new RuntimeException("Tag not found: " + tagId)))
                    .filter(tag -> tag.getUser().getId().equals(user.getId())) // Security: only user's tags
                    .collect(Collectors.toSet());
            expense.setTags(tags);
        }
        
        return mapToDTO(expenseRepository.save(expense));
    }

    @Transactional
    public void deleteExpense(Long id) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        
        Expense expense = expenseRepository.findById(id)
                .filter(e -> e.getUser().getEmail().equals(email))
                .orElseThrow(() -> new RuntimeException("Expense not found or unauthorized"));
        
        expenseRepository.delete(expense);
    }

    public List<CategoryTotalDTO> getCategoryBreakdown() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return expenseRepository.countTotalByCategory(user);
    }

    public List<ExpenseDTO> getExpensesByDateRange(LocalDate start, LocalDate end) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return expenseRepository.findByUserAndDateBetween(user, start, end).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<ExpenseDTO> getAllExpenses() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return expenseRepository.findByUser(user).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public Page<ExpenseDTO> getAllExpensesPaginated(int page, int size, String sortBy) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).descending());
        return expenseRepository.findByUser(user, pageable).map(this::mapToDTO);
    }
    
    // New methods for expanded ExpenseController
    public ExpenseDTO addExpense(ExpenseDTO dto, String email) {
        return addExpense(dto);
    }
    
    public List<ExpenseDTO> getAllExpenses(String email) {
        return getAllExpenses();
    }
    
    public ExpenseDTO getExpenseById(Long id) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
        return mapToDTO(expense);
    }
    
    public List<ExpenseDTO> createBulkExpenses(List<ExpenseDTO> dtos, String email) {
        return dtos.stream().map(this::addExpense).collect(Collectors.toList());
    }
    
    public void deleteBulkExpenses(List<Long> ids) {
        ids.forEach(this::deleteExpense);
    }
    
    public ExpenseDTO duplicateExpense(Long id) {
        ExpenseDTO original = getExpenseById(id);
        original.setId(null);
        return addExpense(original);
    }
    
    public List<ExpenseDTO> searchExpenses(String query, String email) {
        return getAllExpenses(email).stream()
                .filter(e -> e.getDescription().toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList());
    }
    
    public List<ExpenseDTO> getExpensesByDateRange(LocalDate start, LocalDate end, String email) {
        return getExpensesByDateRange(start, end);
    }
    
    public Page<ExpenseDTO> getAllExpensesPaginated(int page, int size, String sortBy, String email) {
        return getAllExpensesPaginated(page, size, sortBy);
    }
    
    public List<ExpenseDTO> getRecentExpenses(int limit, String email) {
        return getAllExpenses(email).stream().limit(limit).collect(Collectors.toList());
    }
    
    @Transactional
    public ExpenseDTO addTagsToExpense(Long expenseId, List<Long> tagIds, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Expense expense = expenseRepository.findById(expenseId)
                .filter(e -> e.getUser().getEmail().equals(email))
                .orElseThrow(() -> new RuntimeException("Expense not found or unauthorized"));
        
        if (expense.getTags() == null) {
            expense.setTags(new HashSet<>());
        }
        
        Set<Tag> tagsToAdd = tagIds.stream()
                .map(tagId -> tagRepository.findById(tagId)
                        .orElseThrow(() -> new RuntimeException("Tag not found: " + tagId)))
                .filter(tag -> tag.getUser().getId().equals(user.getId())) // Security: only user's tags
                .collect(Collectors.toSet());
        
        expense.getTags().addAll(tagsToAdd);
        Expense saved = expenseRepository.save(expense);
        return mapToDTO(saved);
    }
    
    @Transactional
    public ExpenseDTO removeTagFromExpense(Long expenseId, Long tagId, String email) {
        Expense expense = expenseRepository.findById(expenseId)
                .filter(e -> e.getUser().getEmail().equals(email))
                .orElseThrow(() -> new RuntimeException("Expense not found or unauthorized"));
        
        Tag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new RuntimeException("Tag not found: " + tagId));
        
        if (expense.getTags() != null) {
            expense.getTags().remove(tag);
        }
        
        Expense saved = expenseRepository.save(expense);
        return mapToDTO(saved);
    }
}