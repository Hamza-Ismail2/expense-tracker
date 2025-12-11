package com.expense_tracker.service;

import com.expense_tracker.model.*;
import com.expense_tracker.repository.PasswordResetTokenRepository;
import com.expense_tracker.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthenticationService Unit Tests")
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private PasswordResetTokenRepository resetTokenRepository;

    @InjectMocks
    private AuthenticationService authenticationService;

    private User testUser;
    private RegisterRequest registerRequest;
    private AuthenticationRequest authRequest;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .firstname("John")
                .lastname("Doe")
                .email("john@example.com")
                .password("encoded_password")
                .role(Role.USER)
                .build();

        registerRequest = RegisterRequest.builder()
                .firstname("John")
                .lastname("Doe")
                .email("john@example.com")
                .password("plain_password")
                .build();

        authRequest = AuthenticationRequest.builder()
                .email("john@example.com")
                .password("plain_password")
                .build();
    }

    @Test
    @DisplayName("Given valid register request, when register called, then user is saved with encoded password")
    void givenValidRegisterRequest_whenRegister_thenUserSavedWithEncodedPassword() {
        // Given
        String encodedPassword = "encoded_password";
        String jwtToken = "jwt_token_12345";

        when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn(encodedPassword);
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(jwtService.generateToken(any(User.class))).thenReturn(jwtToken);

        // When
        AuthenticationResponse response = authenticationService.register(registerRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo(jwtToken);

        // Verify password encoding
        verify(passwordEncoder).encode("plain_password");

        // Capture and verify saved user
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        
        User savedUser = userCaptor.getValue();
        assertThat(savedUser.getFirstname()).isEqualTo("John");
        assertThat(savedUser.getLastname()).isEqualTo("Doe");
        assertThat(savedUser.getEmail()).isEqualTo("john@example.com");
        assertThat(savedUser.getPassword()).isEqualTo(encodedPassword);
        assertThat(savedUser.getRole()).isEqualTo(Role.USER);

        verify(jwtService).generateToken(any(User.class));
    }

    @Test
    @DisplayName("Given valid credentials, when authenticate called, then JWT token is returned")
    void givenValidCredentials_whenAuthenticate_thenReturnsJwtToken() {
        // Given
        String jwtToken = "jwt_token_12345";

        when(userRepository.findByEmail(authRequest.getEmail())).thenReturn(Optional.of(testUser));
        when(jwtService.generateToken(testUser)).thenReturn(jwtToken);

        // When
        AuthenticationResponse response = authenticationService.authenticate(authRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo(jwtToken);

        // Verify authentication manager was called
        ArgumentCaptor<UsernamePasswordAuthenticationToken> authCaptor = 
                ArgumentCaptor.forClass(UsernamePasswordAuthenticationToken.class);
        verify(authenticationManager).authenticate(authCaptor.capture());
        
        UsernamePasswordAuthenticationToken authToken = authCaptor.getValue();
        assertThat(authToken.getPrincipal()).isEqualTo("john@example.com");
        assertThat(authToken.getCredentials()).isEqualTo("plain_password");

        verify(userRepository).findByEmail("john@example.com");
        verify(jwtService).generateToken(testUser);
    }

    @Test
    @DisplayName("Given invalid credentials, when authenticate called, then authentication manager throws exception")
    void givenInvalidCredentials_whenAuthenticate_thenAuthenticationManagerThrowsException() {
        // Given
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new RuntimeException("Bad credentials"));

        // When & Then
        assertThatThrownBy(() -> authenticationService.authenticate(authRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Bad credentials");

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtService, never()).generateToken(any(User.class));
    }

    @Test
    @DisplayName("Given valid email, when forgotPassword called, then reset token is generated and saved")
    void givenValidEmail_whenForgotPassword_thenResetTokenGenerated() {
        // Given
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(resetTokenRepository.save(any(PasswordResetToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        String resetToken = authenticationService.forgotPassword(testUser.getEmail());

        // Then
        assertThat(resetToken).isNotNull();
        assertThat(resetToken).isNotEmpty();

        verify(userRepository).findByEmail(testUser.getEmail());

        // Verify token entity is saved
        ArgumentCaptor<PasswordResetToken> tokenCaptor = ArgumentCaptor.forClass(PasswordResetToken.class);
        verify(resetTokenRepository).save(tokenCaptor.capture());

        PasswordResetToken savedToken = tokenCaptor.getValue();
        assertThat(savedToken.getToken()).isEqualTo(resetToken);
        assertThat(savedToken.getUser()).isEqualTo(testUser);
        assertThat(savedToken.isUsed()).isFalse();
        assertThat(savedToken.getExpiryDate()).isAfter(LocalDateTime.now());
    }

    @Test
    @DisplayName("Given user not found, when forgotPassword called, then throws RuntimeException")
    void givenUserNotFound_whenForgotPassword_thenThrowsRuntimeException() {
        // Given
        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> authenticationService.forgotPassword("nonexistent@example.com"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("User not found");

        verify(resetTokenRepository, never()).save(any(PasswordResetToken.class));
    }

    @Test
    @DisplayName("Given valid token, when resetPassword called, then password is updated")
    void givenValidToken_whenResetPassword_thenPasswordUpdated() {
        // Given
        String resetToken = "valid_reset_token";
        String newPassword = "new_password";
        String encodedNewPassword = "encoded_new_password";

        PasswordResetToken passwordResetToken = PasswordResetToken.builder()
                .token(resetToken)
                .user(testUser)
                .expiryDate(LocalDateTime.now().plusHours(1))
                .used(false)
                .build();

        when(resetTokenRepository.findByToken(resetToken)).thenReturn(Optional.of(passwordResetToken));
        when(passwordEncoder.encode(newPassword)).thenReturn(encodedNewPassword);

        // When
        authenticationService.resetPassword(resetToken, newPassword);

        // Then
        verify(resetTokenRepository).findByToken(resetToken);
        verify(passwordEncoder).encode(newPassword);
        
        // Verify user password is updated
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertThat(userCaptor.getValue().getPassword()).isEqualTo(encodedNewPassword);

        // Verify token is marked as used
        ArgumentCaptor<PasswordResetToken> tokenCaptor = ArgumentCaptor.forClass(PasswordResetToken.class);
        verify(resetTokenRepository).save(tokenCaptor.capture());
        assertThat(tokenCaptor.getValue().isUsed()).isTrue();
    }

    @Test
    @DisplayName("Given expired token, when resetPassword called, then throws RuntimeException")
    void givenExpiredToken_whenResetPassword_thenThrowsRuntimeException() {
        // Given
        String resetToken = "expired_token";
        
        PasswordResetToken passwordResetToken = PasswordResetToken.builder()
                .token(resetToken)
                .user(testUser)
                .expiryDate(LocalDateTime.now().minusHours(1)) // Expired
                .used(false)
                .build();

        when(resetTokenRepository.findByToken(resetToken)).thenReturn(Optional.of(passwordResetToken));

        // When & Then
        assertThatThrownBy(() -> authenticationService.resetPassword(resetToken, "new_password"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Reset token has expired");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Given used token, when resetPassword called, then throws RuntimeException")
    void givenUsedToken_whenResetPassword_thenThrowsRuntimeException() {
        // Given
        String resetToken = "used_token";
        
        PasswordResetToken passwordResetToken = PasswordResetToken.builder()
                .token(resetToken)
                .user(testUser)
                .expiryDate(LocalDateTime.now().plusHours(1))
                .used(true) // Already used
                .build();

        when(resetTokenRepository.findByToken(resetToken)).thenReturn(Optional.of(passwordResetToken));

        // When & Then
        assertThatThrownBy(() -> authenticationService.resetPassword(resetToken, "new_password"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Reset token has already been used");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Given invalid token, when resetPassword called, then throws RuntimeException")
    void givenInvalidToken_whenResetPassword_thenThrowsRuntimeException() {
        // Given
        when(resetTokenRepository.findByToken("invalid_token")).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> authenticationService.resetPassword("invalid_token", "new_password"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Invalid reset token");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Given valid token, when refreshToken called, then new JWT token is returned")
    void givenValidToken_whenRefreshToken_thenNewTokenReturned() {
        // Given
        String oldToken = "old_jwt_token";
        String newToken = "new_jwt_token";

        when(jwtService.extractUsername(oldToken)).thenReturn(testUser.getEmail());
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(jwtService.isTokenValid(oldToken, testUser)).thenReturn(true);
        when(jwtService.generateToken(testUser)).thenReturn(newToken);

        // When
        AuthenticationResponse response = authenticationService.refreshToken(oldToken);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo(newToken);

        verify(jwtService).extractUsername(oldToken);
        verify(jwtService).isTokenValid(oldToken, testUser);
        verify(jwtService).generateToken(testUser);
    }

    @Test
    @DisplayName("Given invalid token, when refreshToken called, then throws RuntimeException")
    void givenInvalidToken_whenRefreshToken_thenThrowsRuntimeException() {
        // Given
        String invalidToken = "invalid_token";

        when(jwtService.extractUsername(invalidToken)).thenReturn(testUser.getEmail());
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(jwtService.isTokenValid(invalidToken, testUser)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> authenticationService.refreshToken(invalidToken))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Token refresh failed");

        verify(jwtService, never()).generateToken(any(User.class));
    }
}

