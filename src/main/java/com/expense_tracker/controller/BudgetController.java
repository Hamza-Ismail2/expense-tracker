package com.expense_tracker.controller;

import com.expense_tracker.model.Category;
import com.expense_tracker.model.dto.BudgetDTO;
import com.expense_tracker.model.dto.BudgetProgressDTO;
import com.expense_tracker.service.BudgetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
@Tag(name = "Budgets", description = "Budget creation, tracking, and monitoring APIs")
public class BudgetController {

    private final BudgetService service;

    @PostMapping
    @Operation(summary = "Create budget", description = "Create a new budget for a specific category")
    public ResponseEntity<BudgetDTO> createBudget(
            @RequestBody BudgetDTO dto,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createBudget(dto, authentication.getName()));
    }

    @GetMapping
    @Operation(summary = "Get all budgets", description = "Retrieve all budgets for the authenticated user")
    public ResponseEntity<List<BudgetDTO>> getAllBudgets(Authentication authentication) {
        return ResponseEntity.ok(service.getAllBudgets(authentication.getName()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get budget by ID", description = "Retrieve a specific budget by its ID")
    public ResponseEntity<BudgetDTO> getBudgetById(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(service.getBudgetById(id, authentication.getName()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update budget", description = "Update an existing budget's details")
    public ResponseEntity<BudgetDTO> updateBudget(
            @PathVariable Long id,
            @RequestBody BudgetDTO dto,
            Authentication authentication) {
        return ResponseEntity.ok(service.updateBudget(id, dto, authentication.getName()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete budget", description = "Delete a budget by its ID")
    public ResponseEntity<Void> deleteBudget(
            @PathVariable Long id,
            Authentication authentication) {
        service.deleteBudget(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/progress")
    @Operation(summary = "Get budget progress", description = "Check budget progress including spent amount and remaining balance")
    public ResponseEntity<BudgetProgressDTO> getBudgetProgress(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(service.getBudgetProgress(id, authentication.getName()));
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Get budget by category", description = "Retrieve budget for a specific category")
    public ResponseEntity<BudgetDTO> getBudgetByCategory(
            @PathVariable Category category,
            Authentication authentication) {
        return ResponseEntity.ok(service.getBudgetByCategory(category, authentication.getName()));
    }

    @GetMapping("/current-month")
    @Operation(summary = "Get current month budgets", description = "Get all active budgets for the current month")
    public ResponseEntity<List<BudgetDTO>> getCurrentMonthBudgets(Authentication authentication) {
        return ResponseEntity.ok(service.getCurrentMonthBudgets(authentication.getName()));
    }

    @GetMapping("/{id}/alerts")
    @Operation(summary = "Get budget alerts", description = "Get alerts if budget threshold is exceeded or approaching limit")
    public ResponseEntity<List<String>> getBudgetAlerts(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(service.getBudgetAlerts(id, authentication.getName()));
    }
}
