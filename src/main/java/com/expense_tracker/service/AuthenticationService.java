package com.expense_tracker.service;

import com.expense_tracker.model.*;
import com.expense_tracker.repository.PasswordResetTokenRepository;
import com.expense_tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final PasswordResetTokenRepository resetTokenRepository;

    public AuthenticationResponse register(RegisterRequest request) {
        // Build User object from request
        var user = User.builder()
                .firstname(request.getFirstname())
                .lastname(request.getLastname())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword())) // Encrypt password
                .role(Role.USER)
                .emailVerified(false) // Explicitly set to false, requires verification
                .build();
        
        repository.save(user); // Save to DB
        
        // Return JWT token immediately so user is logged in
        var jwtToken = jwtService.generateToken(user);
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .build();
    }

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        // Use AuthManager to validate credentials
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        
        // If valid, find user and generate token
        var user = repository.findByEmail(request.getEmail())
                .orElseThrow();
        var jwtToken = jwtService.generateToken(user);
        
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .build();
    }
    
    // Logout - for JWT, client-side token deletion is usually enough
    public void logout(String email) {
        // JWT is stateless - token invalidation would require a blacklist
        // For demo: just log the action
        System.out.println("User logged out: " + email);
    }
    
    // Refresh Token - generate new token from existing valid token
    public AuthenticationResponse refreshToken(String oldToken) {
        try {
            String email = jwtService.extractUsername(oldToken);
            User user = repository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            if (jwtService.isTokenValid(oldToken, user)) {
                String newToken = jwtService.generateToken(user);
                return AuthenticationResponse.builder()
                        .token(newToken)
                        .build();
            }
        } catch (Exception e) {
            throw new RuntimeException("Invalid token");
        }
        throw new RuntimeException("Token refresh failed");
    }
    
    // Forgot Password - generate reset token
    @Transactional
    public String forgotPassword(String email) {
        User user = repository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Generate unique reset token
        String resetToken = UUID.randomUUID().toString();
        
        // Create reset token entity (valid for 1 hour)
        PasswordResetToken passwordResetToken = PasswordResetToken.builder()
                .token(resetToken)
                .user(user)
                .expiryDate(LocalDateTime.now().plusHours(1))
                .used(false)
                .build();
        
        resetTokenRepository.save(passwordResetToken);
        
        // In production: send email with reset link
        // For demo: return the token directly
        System.out.println("Password reset token for " + email + ": " + resetToken);
        
        return resetToken; // Return token for testing (in production, send via email)
    }
    
    // Reset Password - validate token and update password
    @Transactional
    public void resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = resetTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid reset token"));
        
        if (resetToken.isExpired()) {
            throw new RuntimeException("Reset token has expired");
        }
        
        if (resetToken.isUsed()) {
            throw new RuntimeException("Reset token has already been used");
        }
        
        // Update user password
        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        repository.save(user);
        
        // Mark token as used
        resetToken.setUsed(true);
        resetTokenRepository.save(resetToken);
        
        System.out.println("Password reset successful for user: " + user.getEmail());
    }
    
    // Verify Email - mark user as verified
    @Transactional
    public void verifyEmail(String email) {
        User user = repository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Check if already verified
        if (Boolean.TRUE.equals(user.getEmailVerified())) {
            System.out.println("Email already verified for user: " + email);
            return;
        }
        
        // In production: validate email verification token
        // For demo: directly mark as verified
        user.setEmailVerified(true);
        repository.save(user);
        System.out.println("Email verified successfully for user: " + email);
    }
    
    // Resend Verification Email
    public void resendVerificationEmail(String email) {
        User user = repository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // In production: generate new verification token and send email
        // For demo: just log the action
        System.out.println("Verification email resent to: " + email);
    }
}