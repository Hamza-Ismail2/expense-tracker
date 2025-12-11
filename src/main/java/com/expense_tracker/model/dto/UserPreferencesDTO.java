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
    private boolean emailNotifications;
    private boolean pushNotifications;
    private boolean budgetAlerts;
    private boolean goalReminders;
    private boolean weeklyReports;
    private boolean monthlyReports;
    private String theme;
    private String defaultView;
    private boolean showBalance;
    private boolean showInsights;
}

