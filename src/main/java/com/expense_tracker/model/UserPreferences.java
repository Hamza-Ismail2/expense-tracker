package com.expense_tracker.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "user_preferences")
public class UserPreferences extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    
    private String currency = "USD";
    private String locale = "en-US";
    private String timezone = "UTC";
    
    private String dateFormat = "yyyy-MM-dd";
    private String timeFormat = "HH:mm";
    
    // Notification preferences
    private boolean emailNotifications = true;
    private boolean pushNotifications = true;
    private boolean budgetAlerts = true;
    private boolean goalReminders = true;
    private boolean weeklyReports = true;
    private boolean monthlyReports = true;
    
    // Display preferences
    private String theme = "LIGHT"; // LIGHT, DARK, AUTO
    private String defaultView = "DASHBOARD"; // DASHBOARD, LIST, CALENDAR
    
    // Privacy preferences
    private boolean showBalance = true;
    private boolean showInsights = true;
}

