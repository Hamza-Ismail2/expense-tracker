package com.expense_tracker.controller;

import com.expense_tracker.model.dto.PaymentMethodDTO;
import com.expense_tracker.model.dto.PaymentMethodStatsDTO;
import com.expense_tracker.service.PaymentMethodService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payment-methods")
@RequiredArgsConstructor
@Tag(name = "Payment Methods", description = "Credit cards, debit cards, and payment method management")
public class PaymentMethodController {

    private final PaymentMethodService service;

    @PostMapping
    @Operation(summary = "Add payment method", description = "Add a new payment method (credit card, debit card, etc.)")
    public ResponseEntity<PaymentMethodDTO> createPaymentMethod(
            @RequestBody PaymentMethodDTO dto,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createPaymentMethod(dto, authentication.getName()));
    }

    @GetMapping
    @Operation(summary = "Get all payment methods", description = "Retrieve all saved payment methods")
    public ResponseEntity<List<PaymentMethodDTO>> getAllPaymentMethods(Authentication authentication) {
        return ResponseEntity.ok(service.getAllPaymentMethods(authentication.getName()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get payment method by ID", description = "Get details of a specific payment method")
    public ResponseEntity<PaymentMethodDTO> getPaymentMethodById(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(service.getPaymentMethodById(id, authentication.getName()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update payment method", description = "Update payment method details")
    public ResponseEntity<PaymentMethodDTO> updatePaymentMethod(
            @PathVariable Long id,
            @RequestBody PaymentMethodDTO dto,
            Authentication authentication) {
        return ResponseEntity.ok(service.updatePaymentMethod(id, dto, authentication.getName()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete payment method", description = "Remove a payment method")
    public ResponseEntity<Void> deletePaymentMethod(
            @PathVariable Long id,
            Authentication authentication) {
        service.deletePaymentMethod(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/stats")
    @Operation(summary = "Payment method statistics", description = "Get spending statistics for a specific payment method")
    public ResponseEntity<PaymentMethodStatsDTO> getPaymentMethodStats(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(service.getPaymentMethodStats(id, authentication.getName()));
    }
}
