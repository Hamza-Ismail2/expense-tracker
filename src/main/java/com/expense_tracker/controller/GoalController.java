package com.expense_tracker.controller;

import com.expense_tracker.model.dto.GoalContributionDTO;
import com.expense_tracker.model.dto.GoalDTO;
import com.expense_tracker.service.GoalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
@Tag(name = "Financial Goals", description = "Savings goals and financial targets management")
public class GoalController {

    private final GoalService service;

    @PostMapping
    @Operation(summary = "Create goal", description = "Create a new financial or savings goal")
    public ResponseEntity<GoalDTO> createGoal(
            @RequestBody GoalDTO dto,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createGoal(dto, authentication.getName()));
    }

    @GetMapping
    @Operation(summary = "Get all goals", description = "Retrieve all financial goals for the user")
    public ResponseEntity<List<GoalDTO>> getAllGoals(Authentication authentication) {
        return ResponseEntity.ok(service.getAllGoals(authentication.getName()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get goal by ID", description = "Retrieve a specific goal with progress details")
    public ResponseEntity<GoalDTO> getGoalById(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(service.getGoalById(id, authentication.getName()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update goal", description = "Update goal details or target amount")
    public ResponseEntity<GoalDTO> updateGoal(
            @PathVariable Long id,
            @RequestBody GoalDTO dto,
            Authentication authentication) {
        return ResponseEntity.ok(service.updateGoal(id, dto, authentication.getName()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete goal", description = "Delete a financial goal")
    public ResponseEntity<Void> deleteGoal(
            @PathVariable Long id,
            Authentication authentication) {
        service.deleteGoal(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/contribute")
    @Operation(summary = "Contribute to goal", description = "Add money towards achieving a goal")
    public ResponseEntity<GoalDTO> contributeToGoal(
            @PathVariable Long id,
            @RequestBody GoalContributionDTO contributionDTO,
            Authentication authentication) {
        return ResponseEntity.ok(service.contributeToGoal(id, contributionDTO, authentication.getName()));
    }
}
