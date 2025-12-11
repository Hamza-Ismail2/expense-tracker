package com.expense_tracker.controller;

import com.expense_tracker.model.dto.CurrencyConversionRequest;
import com.expense_tracker.model.dto.CurrencyConversionResponse;
import com.expense_tracker.service.CurrencyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/currencies")
@RequiredArgsConstructor
@Tag(name = "Currency", description = "Currency exchange and conversion APIs")
public class CurrencyController {

    private final CurrencyService service;

    @GetMapping
    @Operation(summary = "Get supported currencies", description = "Returns a list of all supported currency codes")
    public ResponseEntity<List<String>> getSupportedCurrencies() {
        return ResponseEntity.ok(service.getSupportedCurrencies());
    }

    @GetMapping("/rates")
    @Operation(summary = "Get exchange rates", description = "Get current exchange rates for a base currency")
    public ResponseEntity<Map<String, BigDecimal>> getExchangeRates(
            @RequestParam(defaultValue = "USD") String baseCurrency) {
        return ResponseEntity.ok(service.getExchangeRates(baseCurrency));
    }

    @PostMapping("/convert")
    @Operation(summary = "Convert currency", description = "Convert an amount from one currency to another")
    public ResponseEntity<CurrencyConversionResponse> convertCurrency(
            @RequestBody CurrencyConversionRequest request) {
        return ResponseEntity.ok(service.convertCurrency(request));
    }

    @GetMapping("/user")
    @Operation(summary = "Get user currency", description = "Get the default currency for the current user")
    public ResponseEntity<String> getUserCurrency() {
        return ResponseEntity.ok(service.getUserCurrency());
    }
}

