package com.expense_tracker.service;

import com.expense_tracker.model.Expense;
import com.expense_tracker.model.User;
import com.expense_tracker.repository.ExpenseRepository;
import com.expense_tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {
    
    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    
    public String generateReport(LocalDate startDate, LocalDate endDate, String format, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Expense> expenses = expenseRepository.findByUserAndDateBetween(user, startDate, endDate);
        
        BigDecimal total = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return String.format("Report generated: %d expenses, Total: %s, Format: %s", 
                expenses.size(), total.toString(), format);
    }
    
    public byte[] exportToCsv(LocalDate startDate, LocalDate endDate, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Expense> expenses = expenseRepository.findByUserAndDateBetween(user, startDate, endDate);
        
        StringBuilder csv = new StringBuilder();
        csv.append("ID,Description,Amount,Category,Date\n");
        
        for (Expense expense : expenses) {
            csv.append(String.format("%d,%s,%.2f,%s,%s\n",
                    expense.getId(),
                    expense.getDescription(),
                    expense.getAmount(),
                    expense.getCategory() != null ? expense.getCategory().name() : "N/A",
                    expense.getDate()));
        }
        
        return csv.toString().getBytes();
    }
    
    public byte[] exportToPdf(LocalDate startDate, LocalDate endDate, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Expense> expenses = expenseRepository.findByUserAndDateBetween(user, startDate, endDate);
        
        BigDecimal total = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // In production, use a PDF library like iText or Apache PDFBox
        // For demo, return mock PDF header
        String pdfContent = String.format("PDF EXPENSE REPORT\n\nPeriod: %s to %s\n\nTotal Expenses: %d\nTotal Amount: $%.2f\n",
                startDate, endDate, expenses.size(), total);
        
        return pdfContent.getBytes();
    }
    
    public List<String> getReportTemplates() {
        return List.of(
                "Monthly Summary",
                "Category Breakdown",
                "Yearly Overview",
                "Tax Report",
                "Budget vs Actual"
        );
    }
    
    public String scheduleReport(String templateName, String frequency, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // In production, would integrate with a scheduler (e.g., Quartz)
        return String.format("Report '%s' scheduled %s for %s", templateName, frequency, user.getEmail());
    }
}
