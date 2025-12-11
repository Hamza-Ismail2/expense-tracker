package com.expense_tracker.controller;

import com.expense_tracker.model.dto.UserPreferencesDTO;
import com.expense_tracker.model.dto.UserProfileDTO;
import com.expense_tracker.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "User profile, preferences, and account management APIs")
public class UserController {

    private final UserService service;

    @GetMapping("/profile")
    @Operation(summary = "Get user profile", description = "Retrieve the authenticated user's profile information")
    public ResponseEntity<UserProfileDTO> getProfile(Authentication authentication) {
        return ResponseEntity.ok(service.getProfile(authentication.getName()));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update profile", description = "Update user profile information (name, phone, etc.)")
    public ResponseEntity<UserProfileDTO> updateProfile(
            @RequestBody UserProfileDTO dto,
            Authentication authentication) {
        return ResponseEntity.ok(service.updateProfile(authentication.getName(), dto));
    }

    @DeleteMapping("/account")
    @Operation(summary = "Delete account", description = "Permanently delete the user account and all associated data")
    public ResponseEntity<Void> deleteAccount(Authentication authentication) {
        service.deleteAccount(authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/change-password")
    @Operation(summary = "Change password", description = "Change user password (requires current password)")
    public ResponseEntity<String> changePassword(
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            Authentication authentication) {
        service.changePassword(authentication.getName(), currentPassword, newPassword);
        return ResponseEntity.ok("Password changed successfully");
    }

    @GetMapping("/preferences")
    @Operation(summary = "Get preferences", description = "Get user preferences (currency, theme, notifications, etc.)")
    public ResponseEntity<UserPreferencesDTO> getPreferences(Authentication authentication) {
        return ResponseEntity.ok(service.getPreferences(authentication.getName()));
    }

    @PutMapping("/preferences")
    @Operation(summary = "Update preferences", description = "Update user preferences and settings")
    public ResponseEntity<UserPreferencesDTO> updatePreferences(
            @RequestBody UserPreferencesDTO dto,
            Authentication authentication) {
        return ResponseEntity.ok(service.updatePreferences(authentication.getName(), dto));
    }

    @PostMapping("/avatar")
    @Operation(summary = "Upload avatar", description = "Upload or update user profile picture")
    public ResponseEntity<String> uploadAvatar(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        String avatarUrl = service.uploadAvatar(authentication.getName(), file);
        return ResponseEntity.ok(avatarUrl);
    }
}
