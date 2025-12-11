package com.expense_tracker.controller;

import com.expense_tracker.model.AuthenticationRequest;
import com.expense_tracker.model.AuthenticationResponse;
import com.expense_tracker.model.RegisterRequest;
import com.expense_tracker.service.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "User registration, login, and account management APIs")
public class AuthController {

    private final AuthenticationService service;

    @PostMapping("/register")
    @Operation(summary = "Register new user", description = "Create a new user account and receive JWT token")
    public ResponseEntity<AuthenticationResponse> register(
            @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(service.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate user with email and password, receive JWT token")
    public ResponseEntity<AuthenticationResponse> authenticate(
            @RequestBody AuthenticationRequest request) {
        return ResponseEntity.ok(service.authenticate(request));
    }

    @PostMapping("/refresh-token")
    @Operation(summary = "Refresh JWT token", description = "Generate a new JWT token using the refresh token")
    public ResponseEntity<AuthenticationResponse> refreshToken(
            @RequestParam String refreshToken) {
        return ResponseEntity.ok(service.refreshToken(refreshToken));
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Forgot password", description = "Request a password reset link to be sent via email")
    public ResponseEntity<String> forgotPassword(@RequestParam String email) {
        return ResponseEntity.ok(service.forgotPassword(email));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Reset password", description = "Reset user password using the token from email")
    public ResponseEntity<String> resetPassword(
            @RequestParam String token,
            @RequestParam String newPassword) {
        service.resetPassword(token, newPassword);
        return ResponseEntity.ok("Password reset successfully");
    }

    @PostMapping("/verify-email")
    @Operation(summary = "Verify email address", description = "Verify user email using the verification token")
    public ResponseEntity<String> verifyEmail(@RequestParam String email) {
        service.verifyEmail(email);
        return ResponseEntity.ok("Email verified successfully");
    }

    @PostMapping("/resend-verification")
    @Operation(summary = "Resend verification email", description = "Send a new email verification link to the user")
    public ResponseEntity<String> resendVerification(@RequestParam String email) {
        service.resendVerificationEmail(email);
        return ResponseEntity.ok("Verification email sent successfully");
    }

    @PostMapping("/logout")
    @Operation(summary = "User logout", description = "Logout user and invalidate the current JWT token")
    public ResponseEntity<String> logout(Authentication authentication) {
        service.logout(authentication.getName());
        return ResponseEntity.ok("Logged out successfully");
    }
}
