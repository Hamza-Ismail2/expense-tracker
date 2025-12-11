package com.expense_tracker.controller;

import com.expense_tracker.service.BackupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/backup")
@RequiredArgsConstructor
@Tag(name = "Backup & Restore", description = "Backup and restore user data")
public class BackupController {

    private final BackupService service;

    @GetMapping("/export")
    @Operation(summary = "Export data", description = "Export all user data for backup purposes")
    public ResponseEntity<?> exportData(Authentication authentication) {
        return ResponseEntity.ok(service.exportUserData(authentication.getName()));
    }

    @PostMapping("/import")
    @Operation(summary = "Import data", description = "Import and restore user data from backup")
    public ResponseEntity<String> importData(
            @RequestParam("file") String fileContent,
            Authentication authentication) {
        service.importUserData(fileContent.getBytes(), authentication.getName());
        return ResponseEntity.ok("Data imported successfully");
    }
}
