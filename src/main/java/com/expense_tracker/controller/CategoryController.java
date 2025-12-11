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

    @GetMapping
    @Operation(summary = "Get all categories", description = "Get list of all expense categories (returns default predefined categories)")
    public ResponseEntity<List<CategoryDTO>> getAll() {
        return ResponseEntity.ok(service.getAllCategories());
    }
    
    @GetMapping("/my-categories")
    @Operation(summary = "Get my customized categories", description = "Get list of categories with your personal customizations applied")
    public ResponseEntity<List<CategoryDTO>> getMyCategoriesCustomized(Authentication authentication) {
        return ResponseEntity.ok(service.getAllCategoriesForUser(authentication.getName()));
    }

    @GetMapping("/{category}")
    @Operation(summary = "Get category by name", description = "Get details of a specific category")
    public ResponseEntity<CategoryDTO> getByName(@PathVariable Category category) {
        return ResponseEntity.ok(service.getCategoryByName(category));
    }
    
    @PutMapping("/{category}/customize")
    @Operation(summary = "Customize category", description = "Customize display name, icon, color, and description for a category (only affects your view)")
    public ResponseEntity<CategoryDTO> customizeCategory(
            @PathVariable Category category,
            @RequestBody CategoryDTO dto,
            Authentication authentication) {
        return ResponseEntity.ok(service.customizeCategory(category, dto, authentication.getName()));
    }
    
    @DeleteMapping("/{category}/customize")
    @Operation(summary = "Reset category customization", description = "Reset a category to its default appearance")
    public ResponseEntity<Void> resetCustomization(
            @PathVariable Category category,
            Authentication authentication) {
        service.resetCategoryCustomization(category, authentication.getName());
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

