package com.expense_tracker.controller;

import com.expense_tracker.model.dto.DashboardOverviewDTO;
import com.expense_tracker.model.dto.ExpenseDTO;
import com.expense_tracker.model.dto.QuickStatsDTO;
import com.expense_tracker.model.dto.RecurringExpenseDTO;
import com.expense_tracker.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Dashboard overview and quick stats")
public class DashboardController {

    private final DashboardService service;

    @GetMapping("/overview")
    @Operation(summary = "Get dashboard overview", description = "Get complete dashboard overview with key metrics")
    public ResponseEntity<DashboardOverviewDTO> getOverview(Authentication authentication) {
        return ResponseEntity.ok(service.getOverview(authentication.getName()));
    }

    @GetMapping("/recent-transactions")
    @Operation(summary = "Recent transactions", description = "Get most recent expense transactions")
    public ResponseEntity<List<ExpenseDTO>> getRecentTransactions(
            @RequestParam(defaultValue = "10") int limit,
            Authentication authentication) {
        return ResponseEntity.ok(service.getRecentTransactions(limit, authentication.getName()));
    }

    @GetMapping("/quick-stats")
    @Operation(summary = "Quick statistics", description = "Get quick statistics for today, week, and month")
    public ResponseEntity<QuickStatsDTO> getQuickStats(Authentication authentication) {
        return ResponseEntity.ok(service.getQuickStats(authentication.getName()));
    }

    @GetMapping("/upcoming-bills")
    @Operation(summary = "Upcoming bills", description = "Get upcoming recurring bills and expenses")
    public ResponseEntity<List<RecurringExpenseDTO>> getUpcomingBills(Authentication authentication) {
        return ResponseEntity.ok(service.getUpcomingBills(authentication.getName()));
    }
}
