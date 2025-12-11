package com.expense_tracker.repository;

import com.expense_tracker.model.PaymentMethod;
import com.expense_tracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Long> {
    
    List<PaymentMethod> findByUser(User user);
    
    List<PaymentMethod> findByUserAndActiveTrue(User user);
    
    Optional<PaymentMethod> findByUserAndIsDefaultTrue(User user);
    
    List<PaymentMethod> findByUserOrderByIsDefaultDescCreatedAtDesc(User user);
}

