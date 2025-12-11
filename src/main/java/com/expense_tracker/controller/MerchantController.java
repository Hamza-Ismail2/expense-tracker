package com.expense_tracker.controller;

import com.expense_tracker.model.dto.MerchantDTO;
import com.expense_tracker.service.MerchantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/merchants")
@RequiredArgsConstructor
@Tag(name = "Merchants", description = "Stores, vendors, and merchant management")
public class MerchantController {

    private final MerchantService service;

    @PostMapping
    @Operation(summary = "Add merchant", description = "Add a new merchant or store")
    public ResponseEntity<MerchantDTO> createMerchant(
            @RequestBody MerchantDTO dto,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createMerchant(dto, authentication.getName()));
    }

    @GetMapping
    @Operation(summary = "Get all merchants", description = "Retrieve all saved merchants and stores")
    public ResponseEntity<List<MerchantDTO>> getAllMerchants(Authentication authentication) {
        return ResponseEntity.ok(service.getAllMerchants(authentication.getName()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get merchant by ID", description = "Get details of a specific merchant")
    public ResponseEntity<MerchantDTO> getMerchantById(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(service.getMerchantById(id, authentication.getName()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update merchant", description = "Update merchant information")
    public ResponseEntity<MerchantDTO> updateMerchant(
            @PathVariable Long id,
            @RequestBody MerchantDTO dto,
            Authentication authentication) {
        return ResponseEntity.ok(service.updateMerchant(id, dto, authentication.getName()));
    }

    @GetMapping("/frequent")
    @Operation(summary = "Frequent merchants", description = "Get most frequently used merchants")
    public ResponseEntity<List<MerchantDTO>> getFrequentMerchants(Authentication authentication) {
        return ResponseEntity.ok(service.getFrequentMerchants(authentication.getName()));
    }
}
