package com.expense_tracker.service;

import com.expense_tracker.model.PaymentMethod;
import com.expense_tracker.model.User;
import com.expense_tracker.model.dto.PaymentMethodDTO;
import com.expense_tracker.model.dto.PaymentMethodStatsDTO;
import com.expense_tracker.repository.ExpenseRepository;
import com.expense_tracker.repository.PaymentMethodRepository;
import com.expense_tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentMethodService {
    
    private final PaymentMethodRepository paymentMethodRepository;
    private final UserRepository userRepository;
    private final ExpenseRepository expenseRepository;
    
    @Transactional
    public PaymentMethodDTO createPaymentMethod(PaymentMethodDTO dto, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        PaymentMethod paymentMethod = PaymentMethod.builder()
                .name(dto.getName())
                .type(dto.getType())
                .lastFourDigits(dto.getLastFourDigits())
                .icon(dto.getIcon())
                .color(dto.getColor())
                .creditLimit(dto.getCreditLimit())
                .currentBalance(dto.getCurrentBalance())
                .user(user)
                .isDefault(dto.isDefault())
                .active(true)
                .build();
        
        PaymentMethod saved = paymentMethodRepository.save(paymentMethod);
        return mapToDTO(saved);
    }
    
    public List<PaymentMethodDTO> getAllPaymentMethods(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return paymentMethodRepository.findByUser(user).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    public PaymentMethodDTO getPaymentMethodById(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        PaymentMethod paymentMethod = paymentMethodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment method not found"));
        
        if (!paymentMethod.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        return mapToDTO(paymentMethod);
    }
    
    @Transactional
    public PaymentMethodDTO updatePaymentMethod(Long id, PaymentMethodDTO dto, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        PaymentMethod paymentMethod = paymentMethodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment method not found"));
        
        if (!paymentMethod.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        if (dto.getName() != null) paymentMethod.setName(dto.getName());
        if (dto.getType() != null) paymentMethod.setType(dto.getType());
        if (dto.getLastFourDigits() != null) paymentMethod.setLastFourDigits(dto.getLastFourDigits());
        if (dto.getIcon() != null) paymentMethod.setIcon(dto.getIcon());
        if (dto.getColor() != null) paymentMethod.setColor(dto.getColor());
        if (dto.getCreditLimit() != null) paymentMethod.setCreditLimit(dto.getCreditLimit());
        if (dto.getCurrentBalance() != null) paymentMethod.setCurrentBalance(dto.getCurrentBalance());
        if (dto.getIsDefault() != null) paymentMethod.setDefault(dto.getIsDefault());
        if (dto.getActive() != null) paymentMethod.setActive(dto.getActive());
        
        PaymentMethod updated = paymentMethodRepository.save(paymentMethod);
        return mapToDTO(updated);
    }
    
    @Transactional
    public void deletePaymentMethod(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        PaymentMethod paymentMethod = paymentMethodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment method not found"));
        
        if (!paymentMethod.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        paymentMethodRepository.delete(paymentMethod);
    }
    
    public PaymentMethodStatsDTO getPaymentMethodStats(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        PaymentMethod paymentMethod = paymentMethodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment method not found"));
        
        if (!paymentMethod.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        int transactionCount = expenseRepository.findByPaymentMethod(paymentMethod).size();
        BigDecimal totalSpent = expenseRepository.findByPaymentMethod(paymentMethod).stream()
                .map(e -> e.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return PaymentMethodStatsDTO.builder()
                .paymentMethodId(paymentMethod.getId())
                .paymentMethodName(paymentMethod.getName())
                .transactionCount(transactionCount)
                .totalSpent(totalSpent)
                .build();
    }
    
    private PaymentMethodDTO mapToDTO(PaymentMethod paymentMethod) {
        return PaymentMethodDTO.builder()
                .id(paymentMethod.getId())
                .name(paymentMethod.getName())
                .type(paymentMethod.getType())
                .lastFourDigits(paymentMethod.getLastFourDigits())
                .icon(paymentMethod.getIcon())
                .color(paymentMethod.getColor())
                .creditLimit(paymentMethod.getCreditLimit())
                .currentBalance(paymentMethod.getCurrentBalance())
                .isDefault(paymentMethod.isDefault())
                .active(paymentMethod.isActive())
                .build();
    }
}
