package com.expense_tracker.service;

import com.expense_tracker.exception.BudgetExceededException;
import com.expense_tracker.model.*;
import com.expense_tracker.model.dto.CategoryTotalDTO;
import com.expense_tracker.model.dto.ExpenseDTO;
import com.expense_tracker.model.dto.ExpenseUpdateRequest;
import com.expense_tracker.repository.BudgetRepository;
import com.expense_tracker.repository.ExpenseRepository;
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
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;

    private ExpenseDTO mapToDTO(Expense expense) {
        return ExpenseDTO.builder()
                .id(expense.getId())
                .description(expense.getDescription())
                .amount(expense.getAmount())
                .date(expense.getDate())
                .category(expense.getCategory())
                .build();
    }

    private Expense mapToEntity(ExpenseDTO dto, User user) {
        return Expense.builder()
                .description(dto.getDescription())
                .amount(dto.getAmount())
                .date(dto.getDate())
                .category(dto.getCategory())
                .user(user)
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

            if (totalSpent.add(dto.getAmount()).compareTo(budget.getLimitAmount()) > 0) {
                throw new BudgetExceededException("Budget exceeded for " + dto.getCategory());
            }
        }

        Expense expense = mapToEntity(dto, user);
        Expense saved = expenseRepository.save(expense);
        return mapToDTO(saved);
    }

    @Transactional
    public ExpenseDTO updateExpense(Long id, ExpenseUpdateRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        
        Expense expense = expenseRepository.findById(id)
                .filter(e -> e.getUser().getEmail().equals(email))
                .orElseThrow(() -> new RuntimeException("Expense not found or unauthorized"));

        expense.setAmount(request.getAmount());
        expense.setDescription(request.getDescription());
        expense.setCategory(request.getCategory());
        expense.setDate(request.getDate());
        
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
}