package com.expense_tracker.controller;

import com.expense_tracker.model.dto.ExpenseDTO;
import com.expense_tracker.model.dto.ExpenseUpdateRequest;
import com.expense_tracker.service.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
@Tag(name = "Expenses", description = "Expense management APIs - Create, view, update, and delete expenses")
public class ExpenseController {

    private final ExpenseService service;

    @PostMapping
    @Operation(summary = "Create expense", description = "Add a new expense with description, amount, category, and date")
    public ResponseEntity<ExpenseDTO> createExpense(
            @RequestBody ExpenseDTO dto,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.addExpense(dto, authentication.getName()));
    }

    @GetMapping
    @Operation(summary = "Get all expenses", description = "Retrieve all expenses for the authenticated user")
    public ResponseEntity<List<ExpenseDTO>> getAll(Authentication authentication) {
        return ResponseEntity.ok(service.getAllExpenses(authentication.getName()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get expense by ID", description = "Retrieve a specific expense by its ID")
    public ResponseEntity<ExpenseDTO> getExpenseById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getExpenseById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update expense", description = "Update an existing expense details")
    public ResponseEntity<ExpenseDTO> updateExpense(
            @PathVariable Long id,
            @RequestBody ExpenseUpdateRequest request) {
        return ResponseEntity.ok(service.updateExpense(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete expense", description = "Delete an expense by its ID")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long id) {
        service.deleteExpense(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/bulk")
    @Operation(summary = "Bulk create expenses", description = "Create multiple expenses at once")
    public ResponseEntity<List<ExpenseDTO>> bulkCreateExpenses(
            @RequestBody List<ExpenseDTO> dtos,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createBulkExpenses(dtos, authentication.getName()));
    }

    @DeleteMapping("/bulk")
    @Operation(summary = "Bulk delete expenses", description = "Delete multiple expenses by providing their IDs")
    public ResponseEntity<Void> bulkDeleteExpenses(@RequestBody List<Long> ids) {
        service.deleteBulkExpenses(ids);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/duplicate")
    @Operation(summary = "Duplicate expense", description = "Create a copy of an existing expense")
    public ResponseEntity<ExpenseDTO> duplicateExpense(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.duplicateExpense(id));
    }

    @GetMapping("/search")
    @Operation(summary = "Search expenses", description = "Search expenses by description or notes")
    public ResponseEntity<List<ExpenseDTO>> searchExpenses(
            @RequestParam String query,
            Authentication authentication) {
        return ResponseEntity.ok(service.searchExpenses(query, authentication.getName()));
    }

    @GetMapping("/filter")
    @Operation(summary = "Filter by date range", description = "Get expenses within a specific date range")
    public ResponseEntity<List<ExpenseDTO>> getByDate(
            @RequestParam LocalDate start,
            @RequestParam LocalDate end,
            Authentication authentication) {
        return ResponseEntity.ok(service.getExpensesByDateRange(start, end, authentication.getName()));
    }

    @GetMapping("/paginated")
    @Operation(summary = "Get paginated expenses", description = "Retrieve expenses with pagination and sorting")
    public ResponseEntity<Page<ExpenseDTO>> getAllPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "date") String sortBy,
            Authentication authentication) {
        return ResponseEntity.ok(service.getAllExpensesPaginated(page, size, sortBy, authentication.getName()));
    }

    @GetMapping("/recent")
    @Operation(summary = "Get recent expenses", description = "Get the most recent expenses (default: last 5)")
    public ResponseEntity<List<ExpenseDTO>> getRecentExpenses(
            @RequestParam(defaultValue = "5") int limit,
            Authentication authentication) {
        return ResponseEntity.ok(service.getRecentExpenses(limit, authentication.getName()));
    }

    @PostMapping("/{id}/tags")
    @Operation(summary = "Add tags to expense", description = "Add one or more tags to an existing expense")
    public ResponseEntity<ExpenseDTO> addTagsToExpense(
            @PathVariable Long id,
            @RequestBody List<Long> tagIds,
            Authentication authentication) {
        return ResponseEntity.ok(service.addTagsToExpense(id, tagIds, authentication.getName()));
    }

    @DeleteMapping("/{id}/tags/{tagId}")
    @Operation(summary = "Remove tag from expense", description = "Remove a specific tag from an expense")
    public ResponseEntity<ExpenseDTO> removeTagFromExpense(
            @PathVariable Long id,
            @PathVariable Long tagId,
            Authentication authentication) {
        return ResponseEntity.ok(service.removeTagFromExpense(id, tagId, authentication.getName()));
    }
}
