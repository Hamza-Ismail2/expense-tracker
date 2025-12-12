package com.expense_tracker.service;

import com.expense_tracker.model.Goal;
import com.expense_tracker.model.GoalStatus;
import com.expense_tracker.model.NotificationType;
import com.expense_tracker.model.NotificationPriority;
import com.expense_tracker.model.User;
import com.expense_tracker.model.dto.GoalContributionDTO;
import com.expense_tracker.model.dto.GoalDTO;
import com.expense_tracker.repository.GoalRepository;
import com.expense_tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GoalService {
    
    private final GoalRepository goalRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    
    @Transactional
    public GoalDTO createGoal(GoalDTO dto, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Goal goal = Goal.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .targetAmount(dto.getTargetAmount())
                .currentAmount(BigDecimal.ZERO)
                .targetDate(dto.getTargetDate())
                .startDate(dto.getStartDate())
                .status(dto.getStatus() != null ? dto.getStatus() : GoalStatus.IN_PROGRESS)
                .icon(dto.getIcon())
                .color(dto.getColor())
                .user(user)
                .build();
        
        Goal saved = goalRepository.save(goal);
        return mapToDTO(saved);
    }
    
    public List<GoalDTO> getAllGoals(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return goalRepository.findByUser(user).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    public GoalDTO getGoalById(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Goal goal = goalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Goal not found"));
        
        if (!goal.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        return mapToDTO(goal);
    }
    
    @Transactional
    public GoalDTO updateGoal(Long id, GoalDTO dto, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Goal goal = goalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Goal not found"));
        
        if (!goal.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        if (dto.getName() != null) goal.setName(dto.getName());
        if (dto.getDescription() != null) goal.setDescription(dto.getDescription());
        if (dto.getTargetAmount() != null) goal.setTargetAmount(dto.getTargetAmount());
        if (dto.getCurrentAmount() != null) goal.setCurrentAmount(dto.getCurrentAmount());
        if (dto.getTargetDate() != null) goal.setTargetDate(dto.getTargetDate());
        if (dto.getStartDate() != null) goal.setStartDate(dto.getStartDate());
        if (dto.getStatus() != null) goal.setStatus(dto.getStatus());
        if (dto.getIcon() != null) goal.setIcon(dto.getIcon());
        if (dto.getColor() != null) goal.setColor(dto.getColor());
        
        Goal updated = goalRepository.save(goal);
        return mapToDTO(updated);
    }
    
    @Transactional
    public void deleteGoal(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Goal goal = goalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Goal not found"));
        
        if (!goal.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        goalRepository.delete(goal);
    }
    
    @Transactional
    public GoalDTO contributeToGoal(Long id, GoalContributionDTO contributionDTO, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Goal goal = goalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Goal not found"));
        
        if (!goal.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        BigDecimal oldAmount = goal.getCurrentAmount();
        BigDecimal newAmount = oldAmount.add(contributionDTO.getAmount());
        goal.setCurrentAmount(newAmount);
        
        // Check for milestone (50%, 75%, 90%)
        BigDecimal progress = newAmount.divide(goal.getTargetAmount(), 4, BigDecimal.ROUND_HALF_UP)
                .multiply(BigDecimal.valueOf(100));
        BigDecimal oldProgress = oldAmount.divide(goal.getTargetAmount(), 4, BigDecimal.ROUND_HALF_UP)
                .multiply(BigDecimal.valueOf(100));
        
        if (progress.compareTo(BigDecimal.valueOf(50)) >= 0 && oldProgress.compareTo(BigDecimal.valueOf(50)) < 0) {
            notificationService.createNotification(
                user,
                "Goal Milestone",
                String.format("You've reached 50%% of your goal '%s'! Keep it up!", goal.getName()),
                NotificationType.GOAL_MILESTONE,
                NotificationPriority.NORMAL
            );
        } else if (progress.compareTo(BigDecimal.valueOf(75)) >= 0 && oldProgress.compareTo(BigDecimal.valueOf(75)) < 0) {
            notificationService.createNotification(
                user,
                "Goal Milestone",
                String.format("You're 75%% there! Goal '%s' is almost complete!", goal.getName()),
                NotificationType.GOAL_MILESTONE,
                NotificationPriority.NORMAL
            );
        } else if (progress.compareTo(BigDecimal.valueOf(90)) >= 0 && oldProgress.compareTo(BigDecimal.valueOf(90)) < 0) {
            notificationService.createNotification(
                user,
                "Goal Milestone",
                String.format("Almost there! Goal '%s' is 90%% complete!", goal.getName()),
                NotificationType.GOAL_MILESTONE,
                NotificationPriority.HIGH
            );
        }
        
        if (newAmount.compareTo(goal.getTargetAmount()) >= 0 && goal.getStatus() != GoalStatus.COMPLETED) {
            goal.setStatus(GoalStatus.COMPLETED);
            notificationService.createNotification(
                user,
                "Goal Achieved! 🎉",
                String.format("Congratulations! You've achieved your goal '%s'!", goal.getName()),
                NotificationType.GOAL_ACHIEVED,
                NotificationPriority.HIGH
            );
        }
        
        Goal updated = goalRepository.save(goal);
        return mapToDTO(updated);
    }
    
    private GoalDTO mapToDTO(Goal goal) {
        BigDecimal progress = goal.getTargetAmount().compareTo(BigDecimal.ZERO) > 0
                ? goal.getCurrentAmount().divide(goal.getTargetAmount(), 4, BigDecimal.ROUND_HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;
        
        return GoalDTO.builder()
                .id(goal.getId())
                .name(goal.getName())
                .description(goal.getDescription())
                .targetAmount(goal.getTargetAmount())
                .currentAmount(goal.getCurrentAmount())
                .targetDate(goal.getTargetDate())
                .startDate(goal.getStartDate())
                .status(goal.getStatus())
                .icon(goal.getIcon())
                .color(goal.getColor())
                .progressPercentage(progress)
                .build();
    }
}
