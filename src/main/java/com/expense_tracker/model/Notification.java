package com.expense_tracker.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "notifications")
public class Notification extends BaseEntity {

    private String title;
    private String message;
    
    @Enumerated(EnumType.STRING)
    private NotificationType type; // BUDGET_ALERT, GOAL_ACHIEVED, BILL_REMINDER, etc.
    
    private boolean read = false;
    
    @Enumerated(EnumType.STRING)
    private NotificationPriority priority = NotificationPriority.NORMAL;
    
    private String actionUrl; // Link to related resource
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}

