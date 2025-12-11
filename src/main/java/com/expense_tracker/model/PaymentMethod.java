package com.expense_tracker.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "payment_methods")
public class PaymentMethod extends BaseEntity {

    private String name; // e.g., "Chase Credit Card", "Cash", "PayPal"
    
    @Enumerated(EnumType.STRING)
    private PaymentMethodType type; // CREDIT_CARD, DEBIT_CARD, CASH, BANK_TRANSFER, E_WALLET
    
    private String lastFourDigits; // For cards
    private String icon; // Icon URL or name
    private String color; // Hex color for UI
    
    private BigDecimal creditLimit; // For credit cards
    private BigDecimal currentBalance; // For tracking
    
    private boolean isDefault = false;
    private boolean active = true;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}

