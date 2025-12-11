package com.expense_tracker.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.Set;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tag extends BaseEntity {

    @Column(unique = true, nullable = false)
    private String name;
    
    private String color;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    // Many-to-Many: Tags <-> Expenses
    @ManyToMany(mappedBy = "tags") // Inverse side
    private Set<Expense> expenses;
}
