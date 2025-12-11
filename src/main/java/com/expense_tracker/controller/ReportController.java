package com.expense_tracker.controller;

import com.expense_tracker.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Tag(name = "Reports", description = "Export financial reports in various formats")
public class ReportController {

    private final ReportService service;

    @GetMapping("/export/csv")
    @Operation(summary = "Export to CSV", description = "Export expenses to CSV file format")
    public ResponseEntity<Resource> exportToCSV(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            Authentication authentication) {
        byte[] csvData = service.exportToCsv(startDate, endDate, authentication.getName());
        Resource resource = new org.springframework.core.io.ByteArrayResource(csvData);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"expenses.csv\"")
                .header(HttpHeaders.CONTENT_TYPE, "text/csv")
                .body(resource);
    }

    @GetMapping("/export/pdf")
    @Operation(summary = "Export to PDF", description = "Generate and download expenses report as PDF")
    public ResponseEntity<Resource> exportToPDF(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            Authentication authentication) {
        byte[] pdfData = service.exportToPdf(startDate, endDate, authentication.getName());
        Resource resource = new org.springframework.core.io.ByteArrayResource(pdfData);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"expenses_report.pdf\"")
                .header(HttpHeaders.CONTENT_TYPE, "application/pdf")
                .body(resource);
    }

    @GetMapping("/monthly-summary")
    @Operation(summary = "Monthly summary report", description = "Get comprehensive monthly expense summary")
    public ResponseEntity<String> getMonthlySummary(
            @RequestParam int month,
            @RequestParam int year,
            Authentication authentication) {
        return ResponseEntity.ok(service.generateReport(
                LocalDate.of(year, month, 1), 
                LocalDate.of(year, month, 1).withDayOfMonth(LocalDate.of(year, month, 1).lengthOfMonth()),
                "text",
                authentication.getName()));
    }
}
