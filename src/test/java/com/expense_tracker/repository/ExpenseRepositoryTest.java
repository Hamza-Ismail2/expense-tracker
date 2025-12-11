package com.expense_tracker.repository;

import com.expense_tracker.model.*;
import com.expense_tracker.model.dto.CategoryTotalDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
@DisplayName("ExpenseRepository Data Access Tests")
class ExpenseRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ExpenseRepository expenseRepository;

    private User testUser;
    private Category foodCategory;
    private Category transportCategory;
    private Merchant testMerchant;
    private PaymentMethod testPaymentMethod;

    @BeforeEach
    void setUp() {
        // Create and persist test user
        testUser = User.builder()
                .firstname("John")
                .lastname("Doe")
                .email("john@example.com")
                .password("encoded_password")
                .role(Role.USER)
                .build();
        entityManager.persist(testUser);

        // Set up categories
        foodCategory = Category.FOOD;
        transportCategory = Category.TRANSPORT;

        // Create and persist test merchant
        testMerchant = Merchant.builder()
                .name("Test Merchant")
                .user(testUser)
                .build();
        entityManager.persist(testMerchant);

        // Create and persist test payment method
        testPaymentMethod = PaymentMethod.builder()
                .name("Credit Card")
                .type(PaymentMethodType.CREDIT_CARD)
                .user(testUser)
                .build();
        entityManager.persist(testPaymentMethod);

        // Create and persist test expenses
        Expense expense1 = Expense.builder()
                .description("Grocery shopping")
                .amount(new BigDecimal("50.00"))
                .date(LocalDate.of(2024, 1, 15))
                .category(foodCategory)
                .user(testUser)
                .merchant(testMerchant)
                .paymentMethod(testPaymentMethod)
                .build();
        entityManager.persist(expense1);

        Expense expense2 = Expense.builder()
                .description("Restaurant dinner")
                .amount(new BigDecimal("75.00"))
                .date(LocalDate.of(2024, 2, 20))
                .category(foodCategory)
                .user(testUser)
                .build();
        entityManager.persist(expense2);

        Expense expense3 = Expense.builder()
                .description("Taxi ride")
                .amount(new BigDecimal("25.00"))
                .date(LocalDate.of(2024, 3, 10))
                .category(transportCategory)
                .user(testUser)
                .build();
        entityManager.persist(expense3);

        entityManager.flush();
    }

    @Test
    @DisplayName("Given user and category, when findByUserAndCategory called, then returns only expenses for that category")
    void givenUserAndCategory_whenFindByUserAndCategory_thenReturnsOnlyExpensesForCategory() {
        // When
        List<Expense> foodExpenses = expenseRepository.findByUserAndCategory(testUser, foodCategory);

        // Then
        assertThat(foodExpenses).hasSize(2);
        assertThat(foodExpenses).allMatch(expense -> expense.getCategory() == foodCategory);
        assertThat(foodExpenses).extracting(Expense::getDescription)
                .containsExactlyInAnyOrder("Grocery shopping", "Restaurant dinner");
    }

    @Test
    @DisplayName("Given user, when findByUser called, then returns all user expenses")
    void givenUser_whenFindByUser_thenReturnsAllUserExpenses() {
        // When
        List<Expense> expenses = expenseRepository.findByUser(testUser);

        // Then
        assertThat(expenses).hasSize(3);
        assertThat(expenses).allMatch(expense -> expense.getUser().equals(testUser));
    }

    @Test
    @DisplayName("Given user and pagination, when findByUser with Pageable called, then returns paginated expenses")
    void givenUserAndPagination_whenFindByUserWithPageable_thenReturnsPaginatedExpenses() {
        // Given
        Pageable pageable = PageRequest.of(0, 2);

        // When
        Page<Expense> expensePage = expenseRepository.findByUser(testUser, pageable);

        // Then
        assertThat(expensePage.getContent()).hasSize(2);
        assertThat(expensePage.getTotalElements()).isEqualTo(3);
        assertThat(expensePage.getTotalPages()).isEqualTo(2);
    }

    @Test
    @DisplayName("Given user, when findByUserOrderByAmountDesc called, then returns expenses sorted by amount descending")
    void givenUser_whenFindByUserOrderByAmountDesc_thenReturnsExpensesSortedByAmountDesc() {
        // When
        List<Expense> expenses = expenseRepository.findByUserOrderByAmountDesc(testUser);

        // Then
        assertThat(expenses).hasSize(3);
        assertThat(expenses.get(0).getAmount()).isEqualByComparingTo(new BigDecimal("75.00"));
        assertThat(expenses.get(1).getAmount()).isEqualByComparingTo(new BigDecimal("50.00"));
        assertThat(expenses.get(2).getAmount()).isEqualByComparingTo(new BigDecimal("25.00"));
    }

    @Test
    @DisplayName("Given user, category and date range, when findByUserAndCategoryAndDateBetween called, then returns filtered expenses")
    void givenUserCategoryAndDateRange_whenFindByUserAndCategoryAndDateBetween_thenReturnsFilteredExpenses() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 2, 28);

        // When
        List<Expense> expenses = expenseRepository.findByUserAndCategoryAndDateBetween(
                testUser, foodCategory, startDate, endDate);

        // Then
        assertThat(expenses).hasSize(2);
        assertThat(expenses).allMatch(expense -> 
                expense.getCategory() == foodCategory &&
                !expense.getDate().isBefore(startDate) &&
                !expense.getDate().isAfter(endDate));
    }

    @Test
    @DisplayName("Given merchant, when findByMerchant called, then returns expenses for that merchant")
    void givenMerchant_whenFindByMerchant_thenReturnsExpensesForMerchant() {
        // When
        List<Expense> expenses = expenseRepository.findByMerchant(testMerchant);

        // Then
        assertThat(expenses).hasSize(1);
        assertThat(expenses.get(0).getMerchant()).isEqualTo(testMerchant);
        assertThat(expenses.get(0).getDescription()).isEqualTo("Grocery shopping");
    }

    @Test
    @DisplayName("Given payment method, when findByPaymentMethod called, then returns expenses for that payment method")
    void givenPaymentMethod_whenFindByPaymentMethod_thenReturnsExpensesForPaymentMethod() {
        // When
        List<Expense> expenses = expenseRepository.findByPaymentMethod(testPaymentMethod);

        // Then
        assertThat(expenses).hasSize(1);
        assertThat(expenses.get(0).getPaymentMethod()).isEqualTo(testPaymentMethod);
    }

    @Test
    @DisplayName("Given amount threshold, when findExpensiveExpenses called, then returns only expenses greater than threshold")
    void givenAmountThreshold_whenFindExpensiveExpenses_thenReturnsOnlyExpensesGreaterThanThreshold() {
        // Given
        BigDecimal threshold = new BigDecimal("50.00");

        // When
        List<Expense> expensiveExpenses = expenseRepository.findExpensiveExpenses(threshold);

        // Then
        assertThat(expensiveExpenses).hasSize(1); // Only 75.00 is > 50.00
        assertThat(expensiveExpenses.get(0).getAmount()).isEqualByComparingTo(new BigDecimal("75.00"));
        assertThat(expensiveExpenses.get(0).getDescription()).isEqualTo("Restaurant dinner");
    }

    @Test
    @DisplayName("Given user and category, when sumAmountByUserAndCategory called, then returns correct sum")
    void givenUserAndCategory_whenSumAmountByUserAndCategory_thenReturnsCorrectSum() {
        // When
        BigDecimal totalFoodExpenses = expenseRepository.sumAmountByUserAndCategory(testUser, foodCategory);

        // Then
        assertThat(totalFoodExpenses).isNotNull();
        assertThat(totalFoodExpenses).isEqualByComparingTo(new BigDecimal("125.00")); // 50.00 + 75.00
    }

    @Test
    @DisplayName("Given user with no expenses in category, when sumAmountByUserAndCategory called, then returns null")
    void givenUserWithNoExpensesInCategory_whenSumAmountByUserAndCategory_thenReturnsNull() {
        // Given
        Category entertainmentCategory = Category.ENTERTAINMENT;

        // When
        BigDecimal totalEntertainmentExpenses = expenseRepository.sumAmountByUserAndCategory(testUser, entertainmentCategory);

        // Then
        assertThat(totalEntertainmentExpenses).isNull();
    }

    @Test
    @DisplayName("Given user with expenses, when countTotalByCategory called, then returns correct category totals")
    void givenUserWithExpenses_whenCountTotalByCategory_thenReturnsCorrectCategoryTotals() {
        // When
        List<CategoryTotalDTO> categoryTotals = expenseRepository.countTotalByCategory(testUser);

        // Then
        assertThat(categoryTotals).hasSize(2);
        
        CategoryTotalDTO foodTotal = categoryTotals.stream()
                .filter(ct -> ct.getCategory() == foodCategory)
                .findFirst()
                .orElseThrow();
        
        assertThat(foodTotal.getTotalAmount()).isEqualByComparingTo(new BigDecimal("125.00"));

        CategoryTotalDTO transportTotal = categoryTotals.stream()
                .filter(ct -> ct.getCategory() == transportCategory)
                .findFirst()
                .orElseThrow();
        
        assertThat(transportTotal.getTotalAmount()).isEqualByComparingTo(new BigDecimal("25.00"));
    }

    @Test
    @DisplayName("Given user and date range, when findByUserAndDateBetween called, then returns expenses within range")
    void givenUserAndDateRange_whenFindByUserAndDateBetween_thenReturnsExpensesWithinRange() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 2, 1);
        LocalDate endDate = LocalDate.of(2024, 3, 31);

        // When
        List<Expense> expenses = expenseRepository.findByUserAndDateBetween(testUser, startDate, endDate);

        // Then
        assertThat(expenses).hasSize(2); // Restaurant dinner and Taxi ride
        assertThat(expenses).allMatch(expense -> 
                !expense.getDate().isBefore(startDate) && 
                !expense.getDate().isAfter(endDate));
    }

    @Test
    @DisplayName("Given user with expenses, when findTop5ByUserOrderByAmountDesc called, then returns top 5 expenses")
    void givenUserWithExpenses_whenFindTop5ByUserOrderByAmountDesc_thenReturnsTop5Expenses() {
        // When
        List<Expense> topExpenses = expenseRepository.findTop5ByUserOrderByAmountDesc(testUser);

        // Then
        assertThat(topExpenses).hasSize(3); // User only has 3 expenses
        assertThat(topExpenses.get(0).getAmount()).isEqualByComparingTo(new BigDecimal("75.00"));
        assertThat(topExpenses).isSortedAccordingTo((e1, e2) -> e2.getAmount().compareTo(e1.getAmount()));
    }

    @Test
    @DisplayName("Given category, when findByCategory called, then returns all expenses for that category")
    void givenCategory_whenFindByCategory_thenReturnsAllExpensesForCategory() {
        // When
        List<Expense> foodExpenses = expenseRepository.findByCategory(foodCategory);

        // Then
        assertThat(foodExpenses).hasSize(2);
        assertThat(foodExpenses).allMatch(expense -> expense.getCategory() == foodCategory);
    }
}

