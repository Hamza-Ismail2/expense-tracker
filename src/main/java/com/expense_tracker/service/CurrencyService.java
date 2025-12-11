package com.expense_tracker.service;

import com.expense_tracker.model.dto.CurrencyConversionRequest;
import com.expense_tracker.model.dto.CurrencyConversionResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CurrencyService {
    
    private final WebClient webClient;
    
    @Value("${currency.api.key:demo}")
    private String apiKey;
    
    @Value("${currency.api.base-url:https://api.exchangerate-api.com/v4/latest}")
    private String baseUrl;

    public CurrencyService(WebClient.Builder builder, 
                          @Value("${currency.api.base-url:https://api.exchangerate-api.com/v4/latest}") String baseUrl) {
        this.webClient = builder.baseUrl(baseUrl).build();
    }

    public String getExchangeRate() {
        return webClient.get()
                .uri("/USD")
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }
    
    public List<String> getSupportedCurrencies() {
        return List.of(
            "USD", "EUR", "GBP", "JPY", "CAD", "AUD", "CHF", "CNY", "INR", 
            "SGD", "HKD", "NZD", "SEK", "NOK", "DKK", "MXN", "BRL", "ZAR"
        );
    }
    
    @SuppressWarnings("unchecked")
    public Map<String, BigDecimal> getExchangeRates(String baseCurrency) {
        try {
            Map<String, Object> response = webClient.get()
                    .uri("/" + baseCurrency)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            
            if (response != null && response.containsKey("rates")) {
                Map<String, Object> rates = (Map<String, Object>) response.get("rates");
                Map<String, BigDecimal> result = new HashMap<>();
                
                rates.forEach((currency, rate) -> {
                    if (rate instanceof Number) {
                        result.put(currency, BigDecimal.valueOf(((Number) rate).doubleValue()));
                    }
                });
                
                return result;
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch exchange rates: " + e.getMessage());
        }
        
        return getFallbackRates(baseCurrency);
    }
    
    public CurrencyConversionResponse convertCurrency(CurrencyConversionRequest request) {
        LocalDateTime timestamp = LocalDateTime.now();
        
        if (request.getFromCurrency().equals(request.getToCurrency())) {
            return CurrencyConversionResponse.builder()
                    .fromCurrency(request.getFromCurrency())
                    .toCurrency(request.getToCurrency())
                    .amount(request.getAmount())
                    .convertedAmount(request.getAmount())
                    .exchangeRate(BigDecimal.ONE)
                    .timestamp(timestamp)
                    .build();
        }
        
        try {
            Map<String, BigDecimal> rates = getExchangeRates(request.getFromCurrency());
            BigDecimal rate = rates.get(request.getToCurrency());
            
            if (rate != null) {
                BigDecimal converted = request.getAmount().multiply(rate)
                        .setScale(2, RoundingMode.HALF_UP);
                
                return CurrencyConversionResponse.builder()
                        .fromCurrency(request.getFromCurrency())
                        .toCurrency(request.getToCurrency())
                        .amount(request.getAmount())
                        .convertedAmount(converted)
                        .exchangeRate(rate)
                        .timestamp(timestamp)
                        .build();
            }
        } catch (Exception e) {
            System.err.println("Currency conversion failed: " + e.getMessage());
        }
        
        return CurrencyConversionResponse.builder()
                .fromCurrency(request.getFromCurrency())
                .toCurrency(request.getToCurrency())
                .amount(request.getAmount())
                .convertedAmount(request.getAmount())
                .exchangeRate(BigDecimal.ONE)
                .timestamp(timestamp)
                .build();
    }
    
    public String getUserCurrency() {
        return "USD";
    }
    
    private Map<String, BigDecimal> getFallbackRates(String baseCurrency) {
        Map<String, BigDecimal> fallbackRates = new HashMap<>();
        
        if ("USD".equals(baseCurrency)) {
            fallbackRates.put("EUR", BigDecimal.valueOf(0.92));
            fallbackRates.put("GBP", BigDecimal.valueOf(0.79));
            fallbackRates.put("JPY", BigDecimal.valueOf(149.50));
            fallbackRates.put("CAD", BigDecimal.valueOf(1.36));
            fallbackRates.put("AUD", BigDecimal.valueOf(1.52));
            fallbackRates.put("INR", BigDecimal.valueOf(83.12));
        } else {
            fallbackRates.put("USD", BigDecimal.ONE);
        }
        
        return fallbackRates;
    }
}
