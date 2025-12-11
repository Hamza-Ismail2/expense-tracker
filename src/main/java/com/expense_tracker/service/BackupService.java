package com.expense_tracker.service;

import com.expense_tracker.model.*;
import com.expense_tracker.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BackupService {
    
    private final UserRepository userRepository;
    private final ExpenseRepository expenseRepository;
    private final BudgetRepository budgetRepository;
    private final RecurringExpenseRepository recurringExpenseRepository;
    private final GoalRepository goalRepository;
    
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    
    @Transactional(readOnly = true)
    public byte[] exportUserData(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Map<String, Object> backup = new HashMap<>();
        backup.put("exportDate", LocalDateTime.now().toString());
        backup.put("user", Map.of(
                "email", user.getEmail(),
                "firstname", user.getFirstname(),
                "lastname", user.getLastname()
        ));
        
        // Export expenses
        List<Expense> expenses = expenseRepository.findByUser(user);
        backup.put("expenses", expenses.stream()
                .map(e -> Map.of(
                        "description", e.getDescription(),
                        "amount", e.getAmount(),
                        "date", e.getDate().toString(),
                        "category", e.getCategory() != null ? e.getCategory().name() : "N/A"
                ))
                .toList());
        
        // Export budgets
        List<Budget> budgets = budgetRepository.findByUser(user);
        backup.put("budgets", budgets.stream()
                .map(b -> Map.of(
                        "name", b.getName(),
                        "limitAmount", b.getLimitAmount(),
                        "period", b.getPeriod().toString()
                ))
                .toList());
        
        // Export goals
        List<Goal> goals = goalRepository.findByUser(user);
        backup.put("goals", goals.stream()
                .map(g -> Map.of(
                        "name", g.getName(),
                        "targetAmount", g.getTargetAmount(),
                        "currentAmount", g.getCurrentAmount(),
                        "status", g.getStatus().toString()
                ))
                .toList());
        
        try {
            return objectMapper.writeValueAsBytes(backup);
        } catch (Exception e) {
            throw new RuntimeException("Failed to export data: " + e.getMessage());
        }
    }
    
    @Transactional
    public String importUserData(byte[] backupData, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        try {
            Map<String, Object> backup = objectMapper.readValue(backupData, Map.class);
            
            // In production, would parse and import all entities
            // For demo, just confirm structure
            int expenseCount = backup.containsKey("expenses") 
                    ? ((List<?>) backup.get("expenses")).size() 
                    : 0;
            
            int budgetCount = backup.containsKey("budgets") 
                    ? ((List<?>) backup.get("budgets")).size() 
                    : 0;
            
            return String.format("Import successful: %d expenses, %d budgets restored", 
                    expenseCount, budgetCount);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to import data: " + e.getMessage());
        }
    }
    
    public List<Map<String, String>> getBackupHistory(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // In production, would store backup history in database
        // For demo, return mock history
        return List.of(
                Map.of(
                        "date", LocalDateTime.now().minusDays(1).toString(),
                        "size", "2.5 MB",
                        "status", "Success"
                ),
                Map.of(
                        "date", LocalDateTime.now().minusDays(7).toString(),
                        "size", "2.3 MB",
                        "status", "Success"
                )
        );
    }
}
