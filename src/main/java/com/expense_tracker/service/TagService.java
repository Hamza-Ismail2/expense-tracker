package com.expense_tracker.service;

import com.expense_tracker.model.Expense;
import com.expense_tracker.model.Tag;
import com.expense_tracker.model.User;
import com.expense_tracker.model.dto.ExpenseDTO;
import com.expense_tracker.model.dto.TagDTO;
import com.expense_tracker.repository.ExpenseRepository;
import com.expense_tracker.repository.TagRepository;
import com.expense_tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TagService {
    
    private final TagRepository tagRepository;
    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public TagDTO createTag(TagDTO dto, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Tag tag = Tag.builder()
                .name(dto.getName())
                .color(dto.getColor())
                .user(user)
                .build();
        
        Tag saved = tagRepository.save(tag);
        return mapToDTO(saved);
    }
    
    public List<TagDTO> getAllTags(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return tagRepository.findByUser(user).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public TagDTO updateTag(Long id, TagDTO dto, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tag not found"));
        
        if (!tag.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        if (dto.getName() != null) tag.setName(dto.getName());
        if (dto.getColor() != null) tag.setColor(dto.getColor());
        
        Tag updated = tagRepository.save(tag);
        return mapToDTO(updated);
    }
    
    @Transactional
    public void deleteTag(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tag not found"));
        
        if (!tag.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        tagRepository.delete(tag);
    }
    
    public List<ExpenseDTO> getExpensesByTag(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tag not found"));
        
        if (!tag.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        return expenseRepository.findByUser(user).stream()
                .filter(expense -> expense.getTags() != null && expense.getTags().contains(tag))
                .map(this::mapExpenseToDTO)
                .collect(Collectors.toList());
    }
    
    public List<TagDTO> getTagSuggestions(String query, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return tagRepository.findByUser(user).stream()
                .filter(tag -> tag.getName().toLowerCase().contains(query.toLowerCase()))
                .map(this::mapToDTO)
                .limit(10)
                .collect(Collectors.toList());
    }
    
    private TagDTO mapToDTO(Tag tag) {
        return TagDTO.builder()
                .id(tag.getId())
                .name(tag.getName())
                .color(tag.getColor())
                .build();
    }
    
    private ExpenseDTO mapExpenseToDTO(Expense expense) {
        ExpenseDTO dto = new ExpenseDTO();
        dto.setId(expense.getId());
        dto.setDescription(expense.getDescription());
        dto.setAmount(expense.getAmount());
        dto.setCategory(expense.getCategory());
        dto.setDate(expense.getDate());
        return dto;
    }
}
