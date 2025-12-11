package com.expense_tracker.repository;

import com.expense_tracker.model.Tag;
import com.expense_tracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {
    
    List<Tag> findByUser(User user);
    
    List<Tag> findByNameContainingIgnoreCase(String name);
}
