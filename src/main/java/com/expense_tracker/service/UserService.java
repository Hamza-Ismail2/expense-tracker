package com.expense_tracker.service;

import com.expense_tracker.model.User;
import com.expense_tracker.model.UserPreferences;
import com.expense_tracker.model.dto.UserPreferencesDTO;
import com.expense_tracker.model.dto.UserProfileDTO;
import com.expense_tracker.repository.UserPreferencesRepository;
import com.expense_tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final UserPreferencesRepository preferencesRepository;
    private final PasswordEncoder passwordEncoder;
    
    private static final String UPLOAD_DIR = "uploads/avatars/";
    
    public UserProfileDTO getProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return UserProfileDTO.builder()
                .id(user.getId())
                .firstname(user.getFirstname())
                .lastname(user.getLastname())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .profilePicture(user.getProfilePicture())
                .emailVerified(user.getEmailVerified())
                .role(user.getRole())
                .build();
    }
    
    @Transactional
    public UserProfileDTO updateProfile(String email, UserProfileDTO dto) {
        // Fetch fresh user data from database (not from JWT token cache)
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Check if email is verified before allowing profile updates
        if (user.getEmailVerified() == null || !user.getEmailVerified()) {
            throw new RuntimeException("Please verify your email before updating your profile. Call POST /auth/verify-email?email=" + email);
        }
        
        if (dto.getFirstname() != null) user.setFirstname(dto.getFirstname());
        if (dto.getLastname() != null) user.setLastname(dto.getLastname());
        if (dto.getPhoneNumber() != null) user.setPhoneNumber(dto.getPhoneNumber());
        
        User updated = userRepository.save(user);
        
        return UserProfileDTO.builder()
                .id(updated.getId())
                .firstname(updated.getFirstname())
                .lastname(updated.getLastname())
                .email(updated.getEmail())
                .phoneNumber(updated.getPhoneNumber())
                .profilePicture(updated.getProfilePicture())
                .emailVerified(updated.getEmailVerified())
                .role(updated.getRole())
                .build();
    }
    
    @Transactional
    public void deleteAccount(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        userRepository.delete(user);
        System.out.println("Account deleted for user: " + email);
    }
    
    @Transactional
    public void changePassword(String email, String currentPassword, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new BadCredentialsException("Current password is incorrect");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        System.out.println("Password changed successfully for user: " + email);
    }
    
    @Transactional
    public UserPreferencesDTO updatePreferences(String email, UserPreferencesDTO dto) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        UserPreferences prefs = preferencesRepository.findByUser(user)
                .orElse(UserPreferences.builder()
                        .user(user)
                        .build());
        
        if (dto.getCurrency() != null) prefs.setCurrency(dto.getCurrency());
        if (dto.getLocale() != null) prefs.setLocale(dto.getLocale());
        if (dto.getTimezone() != null) prefs.setTimezone(dto.getTimezone());
        if (dto.getDateFormat() != null) prefs.setDateFormat(dto.getDateFormat());
        if (dto.getTimeFormat() != null) prefs.setTimeFormat(dto.getTimeFormat());
        if (dto.getTheme() != null) prefs.setTheme(dto.getTheme());
        if (dto.getDefaultView() != null) prefs.setDefaultView(dto.getDefaultView());
        if (dto.getEmailNotifications() != null) prefs.setEmailNotifications(dto.getEmailNotifications());
        if (dto.getPushNotifications() != null) prefs.setPushNotifications(dto.getPushNotifications());
        if (dto.getBudgetAlerts() != null) prefs.setBudgetAlerts(dto.getBudgetAlerts());
        if (dto.getGoalReminders() != null) prefs.setGoalReminders(dto.getGoalReminders());
        if (dto.getWeeklyReports() != null) prefs.setWeeklyReports(dto.getWeeklyReports());
        if (dto.getMonthlyReports() != null) prefs.setMonthlyReports(dto.getMonthlyReports());
        if (dto.getShowBalance() != null) prefs.setShowBalance(dto.getShowBalance());
        if (dto.getShowInsights() != null) prefs.setShowInsights(dto.getShowInsights());
        
        UserPreferences saved = preferencesRepository.save(prefs);
        
        return mapToDTO(saved);
    }
    
    public UserPreferencesDTO getPreferences(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        UserPreferences prefs = preferencesRepository.findByUser(user)
                .orElse(UserPreferences.builder()
                        .user(user)
                        .currency("USD")
                        .locale("en")
                        .timezone("UTC")
                        .theme("light")
                        .emailNotifications(true)
                        .build());
        
        return mapToDTO(prefs);
    }
    
    @Transactional
    public String uploadAvatar(String email, MultipartFile file) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }
        
        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                    ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                    : ".jpg";
            String filename = UUID.randomUUID().toString() + extension;
            
            Path filePath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), filePath);
            
            String avatarUrl = "/avatars/" + filename;
            user.setProfilePicture(avatarUrl);
            userRepository.save(user);
            
            return avatarUrl;
            
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload avatar: " + e.getMessage());
        }
    }
    
    private UserPreferencesDTO mapToDTO(UserPreferences prefs) {
        return UserPreferencesDTO.builder()
                .currency(prefs.getCurrency())
                .locale(prefs.getLocale())
                .timezone(prefs.getTimezone())
                .dateFormat(prefs.getDateFormat())
                .timeFormat(prefs.getTimeFormat())
                .theme(prefs.getTheme())
                .defaultView(prefs.getDefaultView())
                .emailNotifications(prefs.isEmailNotifications())
                .pushNotifications(prefs.isPushNotifications())
                .budgetAlerts(prefs.isBudgetAlerts())
                .goalReminders(prefs.isGoalReminders())
                .weeklyReports(prefs.isWeeklyReports())
                .monthlyReports(prefs.isMonthlyReports())
                .showBalance(prefs.isShowBalance())
                .showInsights(prefs.isShowInsights())
                .build();
    }
}
