package com.expense_tracker.service;

import com.expense_tracker.model.Merchant;
import com.expense_tracker.model.User;
import com.expense_tracker.model.dto.MerchantDTO;
import com.expense_tracker.repository.ExpenseRepository;
import com.expense_tracker.repository.MerchantRepository;
import com.expense_tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MerchantService {
    
    private final MerchantRepository merchantRepository;
    private final UserRepository userRepository;
    private final ExpenseRepository expenseRepository;
    
    @Transactional
    public MerchantDTO createMerchant(MerchantDTO dto, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Merchant merchant = Merchant.builder()
                .name(dto.getName())
                .category(dto.getCategory())
                .logo(dto.getLogo())
                .website(dto.getWebsite())
                .address(dto.getAddress())
                .user(user)
                .build();
        
        Merchant saved = merchantRepository.save(merchant);
        return mapToDTO(saved);
    }
    
    public List<MerchantDTO> getAllMerchants(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return merchantRepository.findByUser(user).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    public MerchantDTO getMerchantById(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Merchant merchant = merchantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Merchant not found"));
        
        if (!merchant.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        return mapToDTO(merchant);
    }
    
    @Transactional
    public MerchantDTO updateMerchant(Long id, MerchantDTO dto, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Merchant merchant = merchantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Merchant not found"));
        
        if (!merchant.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        if (dto.getName() != null) merchant.setName(dto.getName());
        if (dto.getCategory() != null) merchant.setCategory(dto.getCategory());
        if (dto.getLogo() != null) merchant.setLogo(dto.getLogo());
        if (dto.getWebsite() != null) merchant.setWebsite(dto.getWebsite());
        if (dto.getAddress() != null) merchant.setAddress(dto.getAddress());
        
        Merchant updated = merchantRepository.save(merchant);
        return mapToDTO(updated);
    }
    
    public List<MerchantDTO> getFrequentMerchants(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return merchantRepository.findByUser(user).stream()
                .sorted((m1, m2) -> {
                    long count1 = expenseRepository.findByMerchant(m1).size();
                    long count2 = expenseRepository.findByMerchant(m2).size();
                    return Long.compare(count2, count1);
                })
                .limit(10)
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    private MerchantDTO mapToDTO(Merchant merchant) {
        return MerchantDTO.builder()
                .id(merchant.getId())
                .name(merchant.getName())
                .category(merchant.getCategory())
                .logo(merchant.getLogo())
                .website(merchant.getWebsite())
                .address(merchant.getAddress())
                .build();
    }
}
