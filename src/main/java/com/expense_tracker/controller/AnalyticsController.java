package com.expense_tracker.controller;

import com.expense_tracker.model.Category;
import com.expense_tracker.model.dto.*;
import com.expense_tracker.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Financial analytics, trends, and spending insights")
public class AnalyticsController {

    private final AnalyticsService service;

    @GetMapping("/summary")
    @Operation(summary = "Get spending summary", description = "Get overall spending summary for the current month")
    public ResponseEntity<AnalyticsSummaryDTO> getSummary(Authentication authentication) {
        return ResponseEntity.ok(service.getSummary(authentication.getName()));
    }

    @GetMapping("/category-breakdown")
    @Operation(summary = "Category breakdown", description = "Get spending breakdown by category with percentages")
    public ResponseEntity<List<CategoryStatsDTO>> getCategoryBreakdown(Authentication authentication) {
        return ResponseEntity.ok(service.getCategoryBreakdown(authentication.getName()));
    }

    @GetMapping("/trends")
    @Operation(summary = "Spending trends", description = "Get spending trends over time (weekly, monthly, yearly)")
    public ResponseEntity<List<TrendDTO>> getTrends(
            @RequestParam(defaultValue = "month") String period,
            Authentication authentication) {
        return ResponseEntity.ok(service.getTrends(period, authentication.getName()));
    }

    @GetMapping("/monthly-breakdown")
    @Operation(summary = "Monthly breakdown", description = "Get detailed breakdown for a specific month")
    public ResponseEntity<MonthlyBreakdownDTO> getMonthlyBreakdown(
            @RequestParam int month,
            @RequestParam int year,
            Authentication authentication) {
        return ResponseEntity.ok(service.getMonthlyBreakdown(month, year, authentication.getName()));
    }

    @GetMapping("/yearly-breakdown")
    @Operation(summary = "Yearly breakdown", description = "Get detailed breakdown for a specific year")
    public ResponseEntity<MonthlyBreakdownDTO> getYearlyBreakdown(
            @RequestParam int year,
            Authentication authentication) {
        return ResponseEntity.ok(service.getYearlyBreakdown(year, authentication.getName()));
    }

    @GetMapping("/compare")
    @Operation(summary = "Compare periods", description = "Compare spending between two time periods")
    public ResponseEntity<ComparisonDTO> compareExpenses(
            @RequestParam LocalDate startDate1,
            @RequestParam LocalDate endDate1,
            @RequestParam LocalDate startDate2,
            @RequestParam LocalDate endDate2,
            Authentication authentication) {
        return ResponseEntity.ok(service.compareExpenses(startDate1, endDate1, startDate2, endDate2, authentication.getName()));
    }

    @GetMapping("/forecast")
    @Operation(summary = "Spending forecast", description = "Predict future spending based on historical data")
    public ResponseEntity<ForecastDTO> getForecast(
            @RequestParam(defaultValue = "month") String period,
            Authentication authentication) {
        return ResponseEntity.ok(service.getForecast(period, authentication.getName()));
    }

    @GetMapping("/top-expenses")
    @Operation(summary = "Top expenses", description = "Get the highest expenses by amount")
    public ResponseEntity<List<ExpenseDTO>> getTopExpenses(
            @RequestParam(defaultValue = "10") int limit,
            Authentication authentication) {
        return ResponseEntity.ok(service.getTopExpenses(limit, authentication.getName()));
    }
}
