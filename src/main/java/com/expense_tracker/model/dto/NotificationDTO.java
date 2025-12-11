package com.expense_tracker.model.dto;

import com.expense_tracker.model.NotificationType;
import com.expense_tracker.model.NotificationPriority;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDTO {
    private Long id;
    private String title;
    private String message;
    private NotificationType type;
    private boolean read;
    private NotificationPriority priority;
    private String actionUrl;
    private LocalDateTime createdAt;
}

