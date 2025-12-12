package com.expense_tracker.service;

import com.expense_tracker.model.Category;
import com.expense_tracker.model.RecurringExpense;
import com.expense_tracker.model.User;
import com.expense_tracker.model.dto.RecurringExpenseDTO;
import com.expense_tracker.repository.RecurringExpenseRepository;
import com.expense_tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecurringExpenseService {
    
    private final RecurringExpenseRepository recurringExpenseRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public RecurringExpenseDTO createRecurringExpense(RecurringExpenseDTO dto, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Category is enum, not entity - use directly from DTO
        Category category = dto.getCategory() != null ? dto.getCategory() : Category.OTHER;
        
        RecurringExpense expense = RecurringExpense.builder()
                .description(dto.getDescription())
                .amount(dto.getAmount())
                .category(category)
                .frequency(dto.getFrequency())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .user(user)
                .active(true)
                .build();
        
        RecurringExpense saved = recurringExpenseRepository.save(expense);
        return mapToDTO(saved);
    }
    
    public List<RecurringExpenseDTO> getAllRecurringExpenses(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return recurringExpenseRepository.findByUser(user).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    public RecurringExpenseDTO getRecurringExpenseById(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        RecurringExpense expense = recurringExpenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recurring expense not found"));
        
        if (!expense.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        return mapToDTO(expense);
    }
    
    @Transactional
    public RecurringExpenseDTO updateRecurringExpense(Long id, RecurringExpenseDTO dto, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        RecurringExpense expense = recurringExpenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recurring expense not found"));
        
        if (!expense.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        if (dto.getDescription() != null) expense.setDescription(dto.getDescription());
        if (dto.getAmount() != null) expense.setAmount(dto.getAmount());
        if (dto.getCategory() != null) expense.setCategory(dto.getCategory());
        if (dto.getFrequency() != null) expense.setFrequency(dto.getFrequency());
        if (dto.getStartDate() != null) expense.setStartDate(dto.getStartDate());
        if (dto.getEndDate() != null) expense.setEndDate(dto.getEndDate());
        if (dto.getActive() != null) expense.setActive(dto.getActive());
        
        RecurringExpense updated = recurringExpenseRepository.save(expense);
        return mapToDTO(updated);
    }
    
    @Transactional
    public void deleteRecurringExpense(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        RecurringExpense expense = recurringExpenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recurring expense not found"));
        
        if (!expense.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        recurringExpenseRepository.delete(expense);
    }
    
    @Transactional
    public void pauseRecurringExpense(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        RecurringExpense expense = recurringExpenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recurring expense not found"));
        
        if (!expense.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        expense.setActive(false);
        recurringExpenseRepository.save(expense);
    }
    
    @Transactional
    public void resumeRecurringExpense(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        RecurringExpense expense = recurringExpenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recurring expense not found"));
        
        if (!expense.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        expense.setActive(true);
        recurringExpenseRepository.save(expense);
    }
    
    private RecurringExpenseDTO mapToDTO(RecurringExpense expense) {
        return RecurringExpenseDTO.builder()
                .id(expense.getId())
                .description(expense.getDescription())
                .amount(expense.getAmount())
                .category(expense.getCategory())
                .frequency(expense.getFrequency())
                .startDate(expense.getStartDate())
                .endDate(expense.getEndDate())
                .active(expense.isActive())
                .build();
    }
}
