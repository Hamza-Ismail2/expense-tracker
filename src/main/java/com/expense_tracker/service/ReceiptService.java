package com.expense_tracker.service;

import com.expense_tracker.model.Expense;
import com.expense_tracker.model.Receipt;
import com.expense_tracker.model.User;
import com.expense_tracker.model.dto.ReceiptDTO;
import com.expense_tracker.repository.ExpenseRepository;
import com.expense_tracker.repository.ReceiptRepository;
import com.expense_tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReceiptService {
    
    private final ReceiptRepository receiptRepository;
    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    
    private static final String UPLOAD_DIR = "uploads/receipts/";
    
    @Transactional
    public ReceiptDTO uploadReceipt(Long expenseId, MultipartFile file, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
        
        if (!expense.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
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
                    : ".pdf";
            String filename = UUID.randomUUID().toString() + extension;
            
            Path filePath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), filePath);
            
            Receipt receipt = Receipt.builder()
                    .fileName(filename)
                    .fileUrl(filePath.toString())
                    .fileType(file.getContentType())
                    .fileSize(file.getSize())
                    .expense(expense)
                    .user(user)
                    .build();
            
            Receipt saved = receiptRepository.save(receipt);
            return mapToDTO(saved);
            
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload receipt: " + e.getMessage());
        }
    }
    
    public List<ReceiptDTO> getReceiptsByExpense(Long expenseId, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
        
        if (!expense.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        return receiptRepository.findByExpense(expense).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public void deleteReceipt(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Receipt receipt = receiptRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Receipt not found"));
        
        if (!receipt.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        try {
            Path filePath = Paths.get(receipt.getFileUrl());
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            System.err.println("Failed to delete file: " + e.getMessage());
        }
        
        receiptRepository.delete(receipt);
    }
    
    public Resource downloadReceipt(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Receipt receipt = receiptRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Receipt not found"));
        
        if (!receipt.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        try {
            Path filePath = Paths.get(receipt.getFileUrl());
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("Could not read file");
            }
        } catch (Exception e) {
            throw new RuntimeException("Error downloading receipt: " + e.getMessage());
        }
    }
    
    private ReceiptDTO mapToDTO(Receipt receipt) {
        return ReceiptDTO.builder()
                .id(receipt.getId())
                .fileName(receipt.getFileName())
                .fileUrl(receipt.getFileUrl())
                .fileType(receipt.getFileType())
                .fileSize(receipt.getFileSize())
                .expenseId(receipt.getExpense() != null ? receipt.getExpense().getId() : null)
                .build();
    }
}
