package com.expense_tracker.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "merchants")
public class Merchant extends BaseEntity {

    private String name; // e.g., "Starbucks", "Amazon", "Uber"
    
    @Enumerated(EnumType.STRING)
    private Category category;
    
    private String logo; // Logo URL
    private String website;
    private String address;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}

