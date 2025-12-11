package com.expense_tracker.controller;

import com.expense_tracker.model.dto.NotificationDTO;
import com.expense_tracker.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "User notifications and alerts management")
public class NotificationController {

    private final NotificationService service;

    @GetMapping
    @Operation(summary = "Get all notifications", description = "Retrieve all notifications for the user")
    public ResponseEntity<List<NotificationDTO>> getAllNotifications(Authentication authentication) {
        return ResponseEntity.ok(service.getAllNotifications(authentication.getName()));
    }

    @GetMapping("/unread")
    @Operation(summary = "Get unread notifications", description = "Get only unread notifications")
    public ResponseEntity<List<NotificationDTO>> getUnreadNotifications(Authentication authentication) {
        return ResponseEntity.ok(service.getUnreadNotifications(authentication.getName()));
    }

    @PutMapping("/{id}/read")
    @Operation(summary = "Mark as read", description = "Mark a specific notification as read")
    public ResponseEntity<Void> markAsRead(
            @PathVariable Long id,
            Authentication authentication) {
        service.markAsRead(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete notification", description = "Delete a specific notification")
    public ResponseEntity<Void> deleteNotification(
            @PathVariable Long id,
            Authentication authentication) {
        service.deleteNotification(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/mark-all-read")
    @Operation(summary = "Mark all as read", description = "Mark all notifications as read")
    public ResponseEntity<Void> markAllAsRead(Authentication authentication) {
        service.markAllAsRead(authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    @Operation(summary = "Create notification", description = "Create a new notification manually (for demo/testing)")
    public ResponseEntity<NotificationDTO> createNotification(
            @RequestBody NotificationDTO dto,
            Authentication authentication) {
        return ResponseEntity.ok(service.createNotificationManually(dto, authentication.getName()));
    }
}
