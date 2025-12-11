package com.expense_tracker.service;

import com.expense_tracker.model.Goal;
import com.expense_tracker.model.GoalStatus;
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
        if (dto.getTargetDate() != null) goal.setTargetDate(dto.getTargetDate());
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
        
        BigDecimal newAmount = goal.getCurrentAmount().add(contributionDTO.getAmount());
        goal.setCurrentAmount(newAmount);
        
        if (newAmount.compareTo(goal.getTargetAmount()) >= 0) {
            goal.setStatus(GoalStatus.COMPLETED);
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
