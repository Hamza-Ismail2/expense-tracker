package com.expense_tracker.model;

public enum SplitType {
    EQUAL,         // Split equally among all participants
    PERCENTAGE,    // Split by percentage
    EXACT_AMOUNT,  // Exact amounts specified
    BY_SHARE       // Split by shares (e.g., 2:3:5)
}

