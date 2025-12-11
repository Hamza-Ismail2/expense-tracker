package com.expense_tracker.controller;

import com.expense_tracker.model.dto.ExpenseDTO;
import com.expense_tracker.model.dto.TagDTO;
import com.expense_tracker.service.TagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
@Tag(name = "Tags", description = "Expense tags for categorization and organization")
public class TagController {

    private final TagService service;

    @PostMapping
    public ResponseEntity<TagDTO> create(@RequestBody TagDTO dto, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createTag(dto, authentication.getName()));
    }

    @GetMapping
    public ResponseEntity<List<TagDTO>> getAll(Authentication authentication) {
        return ResponseEntity.ok(service.getAllTags(authentication.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TagDTO> update(
            @PathVariable Long id,
            @RequestBody TagDTO dto,
            Authentication authentication) {
        return ResponseEntity.ok(service.updateTag(id, dto, authentication.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        service.deleteTag(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/expenses")
    @Operation(summary = "Get expenses by tag", description = "Get all expenses associated with a specific tag")
    public ResponseEntity<List<ExpenseDTO>> getExpensesByTag(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(service.getExpensesByTag(id, authentication.getName()));
    }

    @GetMapping("/suggestions")
    public ResponseEntity<List<TagDTO>> getSuggestions(@RequestParam String query, Authentication authentication) {
        return ResponseEntity.ok(service.getTagSuggestions(query, authentication.getName()));
    }
}
