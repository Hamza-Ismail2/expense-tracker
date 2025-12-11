package com.expense_tracker.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "receipts")
public class Receipt extends BaseEntity {

    private String fileName;
    private String fileUrl; // Storage URL
    private String fileType; // image/jpeg, application/pdf, etc.
    private Long fileSize; // in bytes
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expense_id")
    private Expense expense;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}

