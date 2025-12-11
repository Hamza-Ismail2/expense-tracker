package com.expense_tracker.service;

import com.expense_tracker.exception.BudgetExceededException;
import com.expense_tracker.model.*;
import com.expense_tracker.model.dto.CategoryTotalDTO;
import com.expense_tracker.model.dto.ExpenseDTO;
import com.expense_tracker.repository.BudgetRepository;
import com.expense_tracker.repository.ExpenseRepository;
import com.expense_tracker.repository.TagRepository;
import com.expense_tracker.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ExpenseService Unit Tests")
class ExpenseServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TagRepository tagRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private ExpenseService expenseService;

    private User testUser;
    private Category testCategory;
    private ExpenseDTO testExpenseDTO;
    private Expense testExpense;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .firstname("John")
                .lastname("Doe")
                .password("encoded_password")
                .role(Role.USER)
                .build();

        testCategory = Category.FOOD;

        testExpenseDTO = ExpenseDTO.builder()
                .description("Grocery shopping")
                .amount(new BigDecimal("50.00"))
                .date(LocalDate.now())
                .category(testCategory)
                .build();

        testExpense = Expense.builder()
                .description("Grocery shopping")
                .amount(new BigDecimal("50.00"))
                .date(LocalDate.now())
                .category(testCategory)
                .user(testUser)
                .tags(new java.util.HashSet<>())
                .build();
        // Simulate ID being set by JPA
        try {
            java.lang.reflect.Field idField = testExpense.getClass().getSuperclass().getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(testExpense, 1L);
        } catch (Exception e) {
            // ID setting failed, continue without it
        }

        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    @DisplayName("Given valid expense DTO, when addExpense called, then expense is saved successfully")
    void givenValidExpenseDTO_whenAddExpense_thenExpenseSaved() {
        // Given
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(testUser.getEmail());
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(budgetRepository.findByUserAndCategory(testUser, testCategory)).thenReturn(Optional.empty());
        when(expenseRepository.save(any(Expense.class))).thenReturn(testExpense);

        // When
        ExpenseDTO result = expenseService.addExpense(testExpenseDTO);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getDescription()).isEqualTo("Grocery shopping");
        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("50.00"));
        assertThat(result.getCategory()).isEqualTo(testCategory);
        
        verify(userRepository).findByEmail(testUser.getEmail());
        verify(budgetRepository).findByUserAndCategory(testUser, testCategory);
        verify(expenseRepository).save(any(Expense.class));
    }

    @Test
    @DisplayName("Given budget exists and not exceeded, when addExpense called, then expense is saved")
    void givenBudgetExistsAndNotExceeded_whenAddExpense_thenExpenseSaved() {
        // Given
        Budget budget = Budget.builder()
                .category(testCategory)
                .limitAmount(new BigDecimal("500.00"))
                .user(testUser)
                .build();

        BigDecimal currentSpent = new BigDecimal("400.00");

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(testUser.getEmail());
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(budgetRepository.findByUserAndCategory(testUser, testCategory)).thenReturn(Optional.of(budget));
        when(expenseRepository.sumAmountByUserAndCategory(testUser, testCategory)).thenReturn(currentSpent);
        when(expenseRepository.save(any(Expense.class))).thenReturn(testExpense);

        // When
        ExpenseDTO result = expenseService.addExpense(testExpenseDTO);

        // Then
        assertThat(result).isNotNull();
        verify(expenseRepository).sumAmountByUserAndCategory(testUser, testCategory);
        verify(expenseRepository).save(any(Expense.class));
    }

    @Test
    @DisplayName("Given budget exceeded, when addExpense called, then BudgetExceededException is thrown")
    void givenBudgetExceeded_whenAddExpense_thenThrowsBudgetExceededException() {
        // Given
        Budget budget = Budget.builder()
                .category(testCategory)
                .limitAmount(new BigDecimal("100.00"))
                .user(testUser)
                .build();

        BigDecimal currentSpent = new BigDecimal("80.00");
        ExpenseDTO largeExpense = ExpenseDTO.builder()
                .description("Large purchase")
                .amount(new BigDecimal("50.00")) // 80 + 50 = 130 > 100 limit
                .date(LocalDate.now())
                .category(testCategory)
                .build();

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(testUser.getEmail());
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(budgetRepository.findByUserAndCategory(testUser, testCategory)).thenReturn(Optional.of(budget));
        when(expenseRepository.sumAmountByUserAndCategory(testUser, testCategory)).thenReturn(currentSpent);

        // When & Then
        assertThatThrownBy(() -> expenseService.addExpense(largeExpense))
                .isInstanceOf(BudgetExceededException.class)
                .hasMessageContaining("Budget exceeded for " + testCategory);

        verify(expenseRepository, never()).save(any(Expense.class));
    }

    @Test
    @DisplayName("Given null current spent, when addExpense with budget, then expense is saved")
    void givenNullCurrentSpent_whenAddExpenseWithBudget_thenExpenseSaved() {
        // Given
        Budget budget = Budget.builder()
                .category(testCategory)
                .limitAmount(new BigDecimal("500.00"))
                .user(testUser)
                .build();

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(testUser.getEmail());
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(budgetRepository.findByUserAndCategory(testUser, testCategory)).thenReturn(Optional.of(budget));
        when(expenseRepository.sumAmountByUserAndCategory(testUser, testCategory)).thenReturn(null);
        when(expenseRepository.save(any(Expense.class))).thenReturn(testExpense);

        // When
        ExpenseDTO result = expenseService.addExpense(testExpenseDTO);

        // Then
        assertThat(result).isNotNull();
        verify(expenseRepository).save(any(Expense.class));
    }

    @Test
    @DisplayName("Given user not found, when addExpense called, then RuntimeException is thrown")
    void givenUserNotFound_whenAddExpense_thenThrowsRuntimeException() {
        // Given
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(testUser.getEmail());
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> expenseService.addExpense(testExpenseDTO))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("User not found");

        verify(expenseRepository, never()).save(any(Expense.class));
    }

    @Test
    @DisplayName("Given valid pagination params, when getAllExpensesPaginated called, then returns paginated expenses")
    void givenValidPaginationParams_whenGetAllExpensesPaginated_thenReturnsPaginatedExpenses() {
        // Given
        List<Expense> expenses = Arrays.asList(testExpense);
        Page<Expense> expensePage = new PageImpl<>(expenses);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(testUser.getEmail());
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(expenseRepository.findByUser(eq(testUser), any(Pageable.class))).thenReturn(expensePage);

        // When
        Page<ExpenseDTO> result = expenseService.getAllExpensesPaginated(0, 10, "amount");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getDescription()).isEqualTo("Grocery shopping");
        
        verify(expenseRepository).findByUser(eq(testUser), any(Pageable.class));
    }

    @Test
    @DisplayName("Given valid expense ID, when getExpenseById called, then returns expense")
    void givenValidExpenseId_whenGetExpenseById_thenReturnsExpense() {
        // Given
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(testExpense));

        // When
        ExpenseDTO result = expenseService.getExpenseById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getDescription()).isEqualTo("Grocery shopping");
        
        verify(expenseRepository).findById(1L);
    }

    @Test
    @DisplayName("Given invalid expense ID, when getExpenseById called, then throws RuntimeException")
    void givenInvalidExpenseId_whenGetExpenseById_thenThrowsRuntimeException() {
        // Given
        when(expenseRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> expenseService.getExpenseById(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Expense not found");
    }

    @Test
    @DisplayName("Given valid expense ID, when deleteExpense called, then expense is deleted")
    void givenValidExpenseId_whenDeleteExpense_thenExpenseDeleted() {
        // Given
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(testUser.getEmail());
        SecurityContextHolder.setContext(securityContext);
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(testExpense));

        // When
        expenseService.deleteExpense(1L);

        // Then
        verify(expenseRepository).findById(1L);
        verify(expenseRepository).delete(testExpense);
    }

    @Test
    @DisplayName("Given unauthorized user, when deleteExpense called, then throws RuntimeException")
    void givenUnauthorizedUser_whenDeleteExpense_thenThrowsRuntimeException() {
        // Given
        User differentUser = User.builder()
                .email("other@example.com")
                .build();
        
        Expense otherUserExpense = Expense.builder()
                .user(differentUser)
                .build();

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(testUser.getEmail());
        SecurityContextHolder.setContext(securityContext);
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(otherUserExpense));

        // When & Then
        assertThatThrownBy(() -> expenseService.deleteExpense(1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Expense not found or unauthorized");

        verify(expenseRepository, never()).delete(any(Expense.class));
    }

    @Test
    @DisplayName("Given user has expenses, when getAllExpenses called, then returns all expenses")
    void givenUserHasExpenses_whenGetAllExpenses_thenReturnsAllExpenses() {
        // Given
        List<Expense> expenses = Arrays.asList(testExpense);
        
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(testUser.getEmail());
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(expenseRepository.findByUser(testUser)).thenReturn(expenses);

        // When
        List<ExpenseDTO> result = expenseService.getAllExpenses();

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDescription()).isEqualTo("Grocery shopping");
        
        verify(expenseRepository).findByUser(testUser);
    }

    @Test
    @DisplayName("Given date range, when getExpensesByDateRange called, then returns filtered expenses")
    void givenDateRange_whenGetExpensesByDateRange_thenReturnsFilteredExpenses() {
        // Given
        LocalDate start = LocalDate.of(2024, 1, 1);
        LocalDate end = LocalDate.of(2024, 12, 31);
        List<Expense> expenses = Arrays.asList(testExpense);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(testUser.getEmail());
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(expenseRepository.findByUserAndDateBetween(testUser, start, end)).thenReturn(expenses);

        // When
        List<ExpenseDTO> result = expenseService.getExpensesByDateRange(start, end);

        // Then
        assertThat(result).hasSize(1);
        verify(expenseRepository).findByUserAndDateBetween(testUser, start, end);
    }

    @Test
    @DisplayName("Given user exists, when getCategoryBreakdown called, then returns category totals")
    void givenUserExists_whenGetCategoryBreakdown_thenReturnsCategoryTotals() {
        // Given
        CategoryTotalDTO categoryTotal = new CategoryTotalDTO(testCategory, new BigDecimal("150.00"));
        List<CategoryTotalDTO> categoryTotals = Arrays.asList(categoryTotal);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(testUser.getEmail());
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(expenseRepository.countTotalByCategory(testUser)).thenReturn(categoryTotals);

        // When
        List<CategoryTotalDTO> result = expenseService.getCategoryBreakdown();

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCategory()).isEqualTo(testCategory);
        assertThat(result.get(0).getTotalAmount()).isEqualByComparingTo(new BigDecimal("150.00"));
        
        verify(expenseRepository).countTotalByCategory(testUser);
    }
}

