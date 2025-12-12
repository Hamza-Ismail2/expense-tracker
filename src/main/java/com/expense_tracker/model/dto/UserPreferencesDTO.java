package com.expense_tracker.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPreferencesDTO {
    private String currency;
    private String locale;
    private String timezone;
    private String dateFormat;
    private String timeFormat;
    private Boolean emailNotifications;
    private Boolean pushNotifications;
    private Boolean budgetAlerts;
    private Boolean goalReminders;
    private Boolean weeklyReports;
    private Boolean monthlyReports;
    private String theme;
    private String defaultView;
    private Boolean showBalance;
    private Boolean showInsights;
}

