package com.expense_tracker.controller;

import com.expense_tracker.model.dto.ReceiptDTO;
import com.expense_tracker.service.ReceiptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/receipts")
@RequiredArgsConstructor
@Tag(name = "Receipts", description = "Receipt upload, storage, and management")
public class ReceiptController {

    private final ReceiptService service;

    @PostMapping("/upload")
    @Operation(summary = "Upload receipt", description = "Upload a receipt image or PDF for an expense")
    public ResponseEntity<ReceiptDTO> uploadReceipt(
            @RequestParam("file") MultipartFile file,
            @RequestParam Long expenseId,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.uploadReceipt(expenseId, file, authentication.getName()));
    }

    @GetMapping("/{expenseId}")
    @Operation(summary = "Get receipts by expense", description = "Get all receipts for a specific expense")
    public ResponseEntity<List<ReceiptDTO>> getReceiptByExpense(
            @PathVariable Long expenseId,
            Authentication authentication) {
        return ResponseEntity.ok(service.getReceiptsByExpense(expenseId, authentication.getName()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete receipt", description = "Delete a receipt file")
    public ResponseEntity<Void> deleteReceipt(@PathVariable Long id, Authentication authentication) {
        service.deleteReceipt(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/download")
    @Operation(summary = "Download receipt", description = "Download the original receipt file")
    public ResponseEntity<Resource> downloadReceipt(@PathVariable Long id, Authentication authentication) {
        Resource resource = service.downloadReceipt(id, authentication.getName());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}
