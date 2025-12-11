package com.expense_tracker.controller;

import com.expense_tracker.model.dto.RecurringExpenseDTO;
import com.expense_tracker.service.RecurringExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recurring-expenses")
@RequiredArgsConstructor
@Tag(name = "Recurring Expenses", description = "Manage recurring bills and subscriptions")
public class RecurringExpenseController {

    private final RecurringExpenseService service;

    @PostMapping
    @Operation(summary = "Create recurring expense", description = "Set up a recurring expense or subscription")
    public ResponseEntity<RecurringExpenseDTO> createRecurringExpense(
            @RequestBody RecurringExpenseDTO dto,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createRecurringExpense(dto, authentication.getName()));
    }

    @GetMapping
    @Operation(summary = "Get all recurring expenses", description = "Retrieve all recurring expenses and subscriptions")
    public ResponseEntity<List<RecurringExpenseDTO>> getAllRecurringExpenses(Authentication authentication) {
        return ResponseEntity.ok(service.getAllRecurringExpenses(authentication.getName()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get recurring expense by ID", description = "Get details of a specific recurring expense")
    public ResponseEntity<RecurringExpenseDTO> getRecurringExpenseById(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(service.getRecurringExpenseById(id, authentication.getName()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update recurring expense", description = "Update recurring expense details or frequency")
    public ResponseEntity<RecurringExpenseDTO> updateRecurringExpense(
            @PathVariable Long id,
            @RequestBody RecurringExpenseDTO dto,
            Authentication authentication) {
        return ResponseEntity.ok(service.updateRecurringExpense(id, dto, authentication.getName()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete recurring expense", description = "Delete a recurring expense or cancel subscription")
    public ResponseEntity<Void> deleteRecurringExpense(
            @PathVariable Long id,
            Authentication authentication) {
        service.deleteRecurringExpense(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/pause")
    @Operation(summary = "Pause recurring expense", description = "Temporarily pause a recurring expense")
    public ResponseEntity<String> pauseRecurringExpense(
            @PathVariable Long id,
            Authentication authentication) {
        service.pauseRecurringExpense(id, authentication.getName());
        return ResponseEntity.ok("Recurring expense paused");
    }

    @PostMapping("/{id}/resume")
    @Operation(summary = "Resume recurring expense", description = "Resume a paused recurring expense")
    public ResponseEntity<String> resumeRecurringExpense(
            @PathVariable Long id,
            Authentication authentication) {
        service.resumeRecurringExpense(id, authentication.getName());
        return ResponseEntity.ok("Recurring expense resumed");
    }
}
