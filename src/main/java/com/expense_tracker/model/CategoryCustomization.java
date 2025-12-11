package com.expense_tracker.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Allows users to customize display names and properties for predefined categories
 * The actual category (enum) remains unchanged, but display can be personalized
 */
@Entity
@Table(name = "category_customizations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryCustomization {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;  // The actual enum category
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "display_name")
    private String displayName;  // Custom display name
    
    private String icon;
    private String color;
    private String description;
    
    @Column(name = "is_hidden")
    private boolean isHidden = false;  // Allow users to hide categories
}

