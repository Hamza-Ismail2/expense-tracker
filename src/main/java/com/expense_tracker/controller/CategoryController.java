package com.expense_tracker.controller;

import com.expense_tracker.model.Category;
import com.expense_tracker.model.dto.CategoryDTO;
import com.expense_tracker.model.dto.CategoryStatsDTO;
import com.expense_tracker.model.dto.ExpenseDTO;
import com.expense_tracker.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "Expense category management and statistics APIs")
public class CategoryController {

    private final CategoryService service;

    @PostMapping
    @Operation(summary = "Create category", description = "Create a custom expense category")
    public ResponseEntity<CategoryDTO> create(@RequestBody CategoryDTO dto) {
        return ResponseEntity.ok(service.createCategory(dto));
    }

    @GetMapping
    @Operation(summary = "Get all categories", description = "Get list of all available expense categories")
    public ResponseEntity<List<CategoryDTO>> getAll() {
        return ResponseEntity.ok(service.getAllCategories());
    }

    @GetMapping("/{category}")
    @Operation(summary = "Get category by name", description = "Get details of a specific category")
    public ResponseEntity<CategoryDTO> getByName(@PathVariable Category category) {
        return ResponseEntity.ok(service.getCategoryByName(category));
    }

    @PutMapping("/{category}")
    public ResponseEntity<CategoryDTO> update(
            @PathVariable Category category,
            @RequestBody CategoryDTO dto) {
        return ResponseEntity.ok(service.updateCategory(category, dto));
    }

    @DeleteMapping("/{category}")
    public ResponseEntity<Void> delete(@PathVariable Category category) {
        service.deleteCategory(category);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{category}/expenses")
    @Operation(summary = "Get expenses by category", description = "Retrieve all expenses for a specific category")
    public ResponseEntity<?> getExpensesByCategory(
            @PathVariable Category category,
            Authentication authentication) {
        return ResponseEntity.ok(service.getExpensesByCategory(category, authentication.getName()));
    }

    @GetMapping("/{category}/stats")
    @Operation(summary = "Get category statistics", description = "Get spending statistics for a specific category")
    public ResponseEntity<?> getStats(
            @PathVariable Category category,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            Authentication authentication) {
        return ResponseEntity.ok(service.getCategoryStats(category, startDate, endDate, authentication.getName()));
    }

    @GetMapping("/default")
    public ResponseEntity<List<CategoryDTO>> getDefaultCategories() {
        return ResponseEntity.ok(service.getDefaultCategories());
    }
}

