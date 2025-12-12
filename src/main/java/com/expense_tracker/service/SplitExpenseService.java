package com.expense_tracker.service;

import com.expense_tracker.model.Expense;
import com.expense_tracker.model.SplitExpense;
import com.expense_tracker.model.SplitParticipant;
import com.expense_tracker.model.User;
import com.expense_tracker.model.dto.SplitExpenseDTO;
import com.expense_tracker.model.dto.SplitParticipantDTO;
import com.expense_tracker.repository.ExpenseRepository;
import com.expense_tracker.repository.SplitExpenseRepository;
import com.expense_tracker.repository.SplitParticipantRepository;
import com.expense_tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SplitExpenseService {
    
    private final SplitExpenseRepository splitExpenseRepository;
    private final SplitParticipantRepository participantRepository;
    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public SplitExpenseDTO createSplitExpense(SplitExpenseDTO dto, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Expense expense = expenseRepository.findById(dto.getExpenseId())
                .orElseThrow(() -> new RuntimeException("Expense not found"));
        
        if (!expense.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        SplitExpense splitExpense = SplitExpense.builder()
                .expense(expense)
                .splitType(dto.getSplitType())
                .totalAmount(expense.getAmount())
                .settled(false)
                .build();
        
        SplitExpense saved = splitExpenseRepository.save(splitExpense);
        
        List<SplitParticipant> participants = new ArrayList<>();
        if (dto.getParticipants() != null) {
            for (SplitParticipantDTO participantDTO : dto.getParticipants()) {
                SplitParticipant participant = SplitParticipant.builder()
                        .splitExpense(saved)
                        .name(participantDTO.getName())
                        .email(participantDTO.getEmail())
                        .amount(participantDTO.getAmount())
                        .percentage(participantDTO.getPercentage())
                        .shares(participantDTO.getShares())
                        .settled(false)
                        .build();
                participants.add(participantRepository.save(participant));
            }
        }
        
        return mapToDTO(saved, participants);
    }
    
    public List<SplitExpenseDTO> getAllSplitExpenses(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Expense> userExpenses = expenseRepository.findByUser(user);
        
        return splitExpenseRepository.findAll().stream()
                .filter(se -> userExpenses.contains(se.getExpense()))
                .map(se -> mapToDTO(se, participantRepository.findBySplitExpense(se)))
                .collect(Collectors.toList());
    }
    
    public SplitExpenseDTO getSplitExpenseById(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        SplitExpense splitExpense = splitExpenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Split expense not found"));
        
        if (!splitExpense.getExpense().getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        List<SplitParticipant> participants = participantRepository.findBySplitExpense(splitExpense);
        return mapToDTO(splitExpense, participants);
    }
    
    @Transactional
    public SplitExpenseDTO updateSplitExpense(Long id, SplitExpenseDTO dto, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        SplitExpense splitExpense = splitExpenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Split expense not found"));
        
        if (!splitExpense.getExpense().getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        if (dto.getSplitType() != null) splitExpense.setSplitType(dto.getSplitType());
        if (dto.getSettled() != null) splitExpense.setSettled(dto.getSettled());
        
        SplitExpense updated = splitExpenseRepository.save(splitExpense);
        List<SplitParticipant> participants = participantRepository.findBySplitExpense(updated);
        
        return mapToDTO(updated, participants);
    }
    
    @Transactional
    public void settleSplitExpense(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        SplitExpense splitExpense = splitExpenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Split expense not found"));
        
        if (!splitExpense.getExpense().getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        splitExpense.setSettled(true);
        
        List<SplitParticipant> participants = participantRepository.findBySplitExpense(splitExpense);
        participants.forEach(p -> p.setSettled(true));
        
        splitExpenseRepository.save(splitExpense);
        participantRepository.saveAll(participants);
    }
    
    public List<SplitExpenseDTO> getOwedExpenses(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return splitExpenseRepository.findAll().stream()
                .filter(se -> !se.isSettled())
                .filter(se -> participantRepository.findBySplitExpense(se).stream()
                        .anyMatch(p -> p.getEmail() != null && p.getEmail().equals(email) && !p.isSettled()))
                .map(se -> mapToDTO(se, participantRepository.findBySplitExpense(se)))
                .collect(Collectors.toList());
    }
    
    private SplitExpenseDTO mapToDTO(SplitExpense splitExpense, List<SplitParticipant> participants) {
        List<SplitParticipantDTO> participantDTOs = participants.stream()
                .map(p -> SplitParticipantDTO.builder()
                        .id(p.getId())
                        .name(p.getName())
                        .email(p.getEmail())
                        .amount(p.getAmount())
                        .percentage(p.getPercentage())
                        .shares(p.getShares())
                        .settled(p.isSettled())
                        .build())
                .collect(Collectors.toList());
        
        return SplitExpenseDTO.builder()
                .id(splitExpense.getId())
                .expenseId(splitExpense.getExpense().getId())
                .splitType(splitExpense.getSplitType())
                .totalAmount(splitExpense.getTotalAmount())
                .settled(splitExpense.isSettled())
                .participants(participantDTOs)
                .build();
    }
}
