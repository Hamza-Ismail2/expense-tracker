package com.expense_tracker.repository;

import com.expense_tracker.model.Category;
import com.expense_tracker.model.CategoryCustomization;
import com.expense_tracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryCustomizationRepository extends JpaRepository<CategoryCustomization, Long> {
    
    Optional<CategoryCustomization> findByUserAndCategory(User user, Category category);
    
    List<CategoryCustomization> findByUser(User user);
    
    boolean existsByUserAndCategory(User user, Category category);
}

