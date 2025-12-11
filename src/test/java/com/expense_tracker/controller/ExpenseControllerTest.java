package com.expense_tracker.controller;

import com.expense_tracker.model.Category;
import com.expense_tracker.model.dto.ExpenseDTO;
import com.expense_tracker.model.dto.ExpenseUpdateRequest;
import com.expense_tracker.service.ExpenseService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ExpenseController.class)
@DisplayName("ExpenseController Slice Tests")
class ExpenseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ExpenseService expenseService;
    
    @MockBean
    private com.expense_tracker.service.JwtService jwtService;
    
    @MockBean
    private org.springframework.security.core.userdetails.UserDetailsService userDetailsService;
    
    @MockBean
    private com.expense_tracker.repository.UserRepository userRepository;

    private ObjectMapper objectMapper;
    private ExpenseDTO testExpenseDTO;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        testExpenseDTO = ExpenseDTO.builder()
                .id(1L)
                .description("Grocery shopping")
                .amount(new BigDecimal("50.00"))
                .date(LocalDate.now())
                .category(Category.FOOD)
                .build();
    }

    @Test
    @WithMockUser(username = "test@example.com")
    @DisplayName("Given valid expense DTO, when POST /api/expenses, then returns 201 Created")
    void givenValidExpenseDTO_whenCreateExpense_thenReturns201Created() throws Exception {
        // Given
        ExpenseDTO requestDTO = ExpenseDTO.builder()
                .description("Grocery shopping")
                .amount(new BigDecimal("50.00"))
                .date(LocalDate.now())
                .category(Category.FOOD)
                .build();

        when(expenseService.addExpense(any(ExpenseDTO.class), anyString())).thenReturn(testExpenseDTO);

        // When & Then
        mockMvc.perform(post("/api/expenses")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.description", is("Grocery shopping")))
                .andExpect(jsonPath("$.amount", is(50.00)))
                .andExpect(jsonPath("$.category", is("FOOD")));

        verify(expenseService).addExpense(any(ExpenseDTO.class), eq("test@example.com"));
    }

    @Test
    @WithMockUser
    @DisplayName("Given invalid expense DTO with null amount, when POST /api/expenses, then returns 400 Bad Request")
    void givenInvalidExpenseDTOWithNullAmount_whenCreateExpense_thenReturns400BadRequest() throws Exception {
        // Given
        ExpenseDTO invalidDTO = ExpenseDTO.builder()
                .description("Invalid expense")
                .amount(null) // Invalid: null amount
                .date(LocalDate.now())
                .category(Category.FOOD)
                .build();

        when(expenseService.addExpense(any(ExpenseDTO.class), anyString()))
                .thenThrow(new IllegalArgumentException("Amount cannot be null"));

        // When & Then
        mockMvc.perform(post("/api/expenses")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDTO)))
                .andExpect(status().is4xxClientError());
    }

    @Test
    @WithMockUser(username = "test@example.com")
    @DisplayName("Given user has expenses, when GET /api/expenses, then returns 200 OK with expense list")
    void givenUserHasExpenses_whenGetAllExpenses_thenReturns200OkWithList() throws Exception {
        // Given
        List<ExpenseDTO> expenses = Arrays.asList(testExpenseDTO);
        when(expenseService.getAllExpenses(anyString())).thenReturn(expenses);

        // When & Then
        mockMvc.perform(get("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].description", is("Grocery shopping")))
                .andExpect(jsonPath("$[0].amount", is(50.00)));

        verify(expenseService).getAllExpenses("test@example.com");
    }

    @Test
    @WithMockUser(username = "test@example.com")
    @DisplayName("Given pagination params, when GET /api/expenses/paginated, then returns paginated response")
    void givenPaginationParams_whenGetExpensesPaginated_thenReturnsPaginatedResponse() throws Exception {
        // Given
        java.util.ArrayList<ExpenseDTO> content = new java.util.ArrayList<>();
        content.add(testExpenseDTO);
        Page<ExpenseDTO> expensePage = new PageImpl<>(content, PageRequest.of(0, 10), 1);
        when(expenseService.getAllExpensesPaginated(anyInt(), anyInt(), anyString(), anyString()))
                .thenReturn(expensePage);

        // When & Then
        mockMvc.perform(get("/api/expenses/paginated")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sortBy", "amount")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements", is(1)))
                .andExpect(jsonPath("$.totalPages", is(1)))
                .andExpect(jsonPath("$.content[0].description", is("Grocery shopping")));

        verify(expenseService).getAllExpensesPaginated(0, 10, "amount", "test@example.com");
    }

    @Test
    @WithMockUser
    @DisplayName("Given valid expense ID, when GET /api/expenses/{id}, then returns 200 OK with expense")
    void givenValidExpenseId_whenGetExpenseById_thenReturns200OkWithExpense() throws Exception {
        // Given
        when(expenseService.getExpenseById(1L)).thenReturn(testExpenseDTO);

        // When & Then
        mockMvc.perform(get("/api/expenses/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.description", is("Grocery shopping")))
                .andExpect(jsonPath("$.amount", is(50.00)));

        verify(expenseService).getExpenseById(1L);
    }

    @Test
    @WithMockUser
    @DisplayName("Given invalid expense ID, when GET /api/expenses/{id}, then returns 404 Not Found")
    void givenInvalidExpenseId_whenGetExpenseById_thenReturns404NotFound() throws Exception {
        // Given
        when(expenseService.getExpenseById(999L))
                .thenThrow(new RuntimeException("Expense not found"));

        // When & Then
        mockMvc.perform(get("/api/expenses/999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is4xxClientError());

        verify(expenseService).getExpenseById(999L);
    }

    @Test
    @WithMockUser
    @DisplayName("Given valid update request, when PUT /api/expenses/{id}, then returns 200 OK with updated expense")
    void givenValidUpdateRequest_whenUpdateExpense_thenReturns200OkWithUpdatedExpense() throws Exception {
        // Given
        ExpenseUpdateRequest updateRequest = new ExpenseUpdateRequest();
        updateRequest.setDescription("Updated description");
        updateRequest.setAmount(new BigDecimal("75.00"));
        updateRequest.setDate(LocalDate.now());
        updateRequest.setCategory(Category.TRANSPORT);

        ExpenseDTO updatedExpense = ExpenseDTO.builder()
                .id(1L)
                .description("Updated description")
                .amount(new BigDecimal("75.00"))
                .date(LocalDate.now())
                .category(Category.TRANSPORT)
                .build();

        when(expenseService.updateExpense(eq(1L), any(ExpenseUpdateRequest.class)))
                .thenReturn(updatedExpense);

        // When & Then
        mockMvc.perform(put("/api/expenses/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.description", is("Updated description")))
                .andExpect(jsonPath("$.amount", is(75.00)))
                .andExpect(jsonPath("$.category", is("TRANSPORT")));

        verify(expenseService).updateExpense(eq(1L), any(ExpenseUpdateRequest.class));
    }

    @Test
    @WithMockUser
    @DisplayName("Given valid expense ID, when DELETE /api/expenses/{id}, then returns 204 No Content")
    void givenValidExpenseId_whenDeleteExpense_thenReturns204NoContent() throws Exception {
        // Given
        doNothing().when(expenseService).deleteExpense(1L);

        // When & Then
        mockMvc.perform(delete("/api/expenses/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        verify(expenseService).deleteExpense(1L);
    }

    @Test
    @WithMockUser
    @DisplayName("Given unauthorized user, when DELETE /api/expenses/{id}, then returns 4xx")
    void givenUnauthorizedUser_whenDeleteExpense_thenReturns4xx() throws Exception {
        // Given
        doThrow(new RuntimeException("Expense not found or unauthorized"))
                .when(expenseService).deleteExpense(1L);

        // When & Then
        mockMvc.perform(delete("/api/expenses/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is4xxClientError());

        verify(expenseService).deleteExpense(1L);
    }

    @Test
    @WithMockUser(username = "test@example.com")
    @DisplayName("Given date range, when GET /api/expenses/filter, then returns filtered expenses")
    void givenDateRange_whenGetExpensesByDateRange_thenReturnsFilteredExpenses() throws Exception {
        // Given
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 12, 31);
        List<ExpenseDTO> expenses = Arrays.asList(testExpenseDTO);

        when(expenseService.getExpensesByDateRange(any(LocalDate.class), any(LocalDate.class), anyString()))
                .thenReturn(expenses);

        // When & Then
        mockMvc.perform(get("/api/expenses/filter")
                        .param("start", "2024-01-01")
                        .param("end", "2024-12-31")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].description", is("Grocery shopping")));

        verify(expenseService).getExpensesByDateRange(any(LocalDate.class), any(LocalDate.class), eq("test@example.com"));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    @DisplayName("Given search query, when GET /api/expenses/search, then returns matching expenses")
    void givenSearchQuery_whenSearchExpenses_thenReturnsMatchingExpenses() throws Exception {
        // Given
        List<ExpenseDTO> expenses = Arrays.asList(testExpenseDTO);
        when(expenseService.searchExpenses(anyString(), anyString())).thenReturn(expenses);

        // When & Then
        mockMvc.perform(get("/api/expenses/search")
                        .param("query", "grocery")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].description", containsString("Grocery")));

        verify(expenseService).searchExpenses("grocery", "test@example.com");
    }

    @Test
    @WithMockUser(username = "test@example.com")
    @DisplayName("Given limit, when GET /api/expenses/recent, then returns recent expenses")
    void givenLimit_whenGetRecentExpenses_thenReturnsRecentExpenses() throws Exception {
        // Given
        List<ExpenseDTO> expenses = Arrays.asList(testExpenseDTO);
        when(expenseService.getRecentExpenses(anyInt(), anyString())).thenReturn(expenses);

        // When & Then
        mockMvc.perform(get("/api/expenses/recent")
                        .param("limit", "5")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        verify(expenseService).getRecentExpenses(5, "test@example.com");
    }

    @Test
    @DisplayName("Given no authentication, when POST /api/expenses, then returns 401 Unauthorized")
    void givenNoAuthentication_whenCreateExpense_thenReturns401Unauthorized() throws Exception {
        // Given
        ExpenseDTO requestDTO = ExpenseDTO.builder()
                .description("Test expense")
                .amount(new BigDecimal("50.00"))
                .date(LocalDate.now())
                .category(Category.FOOD)
                .build();

        // When & Then
        mockMvc.perform(post("/api/expenses")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isUnauthorized());

        verify(expenseService, never()).addExpense(any(ExpenseDTO.class), anyString());
    }
}

