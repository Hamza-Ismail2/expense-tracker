package com.expense_tracker.controller;

import com.expense_tracker.model.dto.SplitExpenseDTO;
import com.expense_tracker.service.SplitExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/split-expenses")
@RequiredArgsConstructor
@Tag(name = "Split Expenses", description = "Split bills and shared expenses with others")
public class SplitExpenseController {

    private final SplitExpenseService service;

    @PostMapping
    @Operation(summary = "Create split expense", description = "Split an expense among multiple people")
    public ResponseEntity<SplitExpenseDTO> createSplitExpense(
            @RequestBody SplitExpenseDTO dto,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createSplitExpense(dto, authentication.getName()));
    }

    @GetMapping
    @Operation(summary = "Get all split expenses", description = "Get all expenses that have been split")
    public ResponseEntity<List<SplitExpenseDTO>> getAllSplitExpenses(Authentication authentication) {
        return ResponseEntity.ok(service.getAllSplitExpenses(authentication.getName()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get split expense by ID", description = "Get details of a specific split expense")
    public ResponseEntity<SplitExpenseDTO> getSplitExpenseById(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(service.getSplitExpenseById(id, authentication.getName()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update split expense", description = "Update split expense details or participants")
    public ResponseEntity<SplitExpenseDTO> updateSplitExpense(
            @PathVariable Long id,
            @RequestBody SplitExpenseDTO dto,
            Authentication authentication) {
        return ResponseEntity.ok(service.updateSplitExpense(id, dto, authentication.getName()));
    }

    @PostMapping("/{id}/settle")
    @Operation(summary = "Settle split expense", description = "Mark a split expense as fully paid/settled")
    public ResponseEntity<Void> settleSplitExpense(
            @PathVariable Long id,
            Authentication authentication) {
        service.settleSplitExpense(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/owed")
    @Operation(summary = "Get owed expenses", description = "Get all unsettled expenses where user owes money")
    public ResponseEntity<List<SplitExpenseDTO>> getOwedExpenses(Authentication authentication) {
        return ResponseEntity.ok(service.getOwedExpenses(authentication.getName()));
    }
}
