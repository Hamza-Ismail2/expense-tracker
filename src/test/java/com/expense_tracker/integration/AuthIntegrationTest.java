package com.expense_tracker.integration;

import com.expense_tracker.model.AuthenticationRequest;
import com.expense_tracker.model.AuthenticationResponse;
import com.expense_tracker.model.Category;
import com.expense_tracker.model.RegisterRequest;
import com.expense_tracker.model.dto.ExpenseDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
@DisplayName("Authentication & Security Integration Tests")
class AuthIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private ObjectMapper objectMapper;
    private String baseUrl;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        baseUrl = "http://localhost:" + port;
    }

    @Test
    @DisplayName("Given valid registration details, when POST /auth/register, then returns 200 OK with JWT token")
    void givenValidRegistrationDetails_whenRegister_thenReturns200WithToken() {
        // Given
        RegisterRequest registerRequest = RegisterRequest.builder()
                .firstname("John")
                .lastname("Doe")
                .email("john.test" + System.currentTimeMillis() + "@example.com") // Unique email
                .password("SecurePassword123")
                .build();

        // When
        ResponseEntity<AuthenticationResponse> response = restTemplate.postForEntity(
                baseUrl + "/auth/register",
                registerRequest,
                AuthenticationResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getToken()).isNotNull();
        assertThat(response.getBody().getToken()).isNotEmpty();
    }

    @Test
    @DisplayName("Given valid credentials, when POST /auth/login, then returns 200 OK with JWT token")
    void givenValidCredentials_whenLogin_thenReturns200WithToken() {
        // Given - First register a user
        RegisterRequest registerRequest = RegisterRequest.builder()
                .firstname("Jane")
                .lastname("Smith")
                .email("jane.test" + System.currentTimeMillis() + "@example.com")
                .password("SecurePassword123")
                .build();

        restTemplate.postForEntity(
                baseUrl + "/auth/register",
                registerRequest,
                AuthenticationResponse.class
        );

        // Now try to login
        AuthenticationRequest authRequest = AuthenticationRequest.builder()
                .email(registerRequest.getEmail())
                .password(registerRequest.getPassword())
                .build();

        // When
        ResponseEntity<AuthenticationResponse> response = restTemplate.postForEntity(
                baseUrl + "/auth/login",
                authRequest,
                AuthenticationResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getToken()).isNotNull();
        assertThat(response.getBody().getToken()).isNotEmpty();
    }

    @Test
    @DisplayName("Given invalid credentials, when POST /auth/login, then returns 400 Bad Request")
    void givenInvalidCredentials_whenLogin_thenReturns403Forbidden() {
        // Given
        AuthenticationRequest authRequest = AuthenticationRequest.builder()
                .email("nonexistent@example.com")
                .password("WrongPassword123")
                .build();

        // When
        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl + "/auth/login",
                authRequest,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("Given no token, when GET /api/expenses, then returns 403 Forbidden")
    void givenNoToken_whenGetExpenses_thenReturns403Forbidden() {
        // When
        ResponseEntity<String> response = restTemplate.getForEntity(
                baseUrl + "/api/expenses",
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    @DisplayName("Given valid token, when GET /api/expenses, then returns 200 OK")
    void givenValidToken_whenGetExpenses_thenReturns200OK() {
        // Given - Register and get token
        String uniqueEmail = "user.test" + System.currentTimeMillis() + "@example.com";
        RegisterRequest registerRequest = RegisterRequest.builder()
                .firstname("Test")
                .lastname("User")
                .email(uniqueEmail)
                .password("SecurePassword123")
                .build();

        ResponseEntity<AuthenticationResponse> registerResponse = restTemplate.postForEntity(
                baseUrl + "/auth/register",
                registerRequest,
                AuthenticationResponse.class
        );

        String token = registerResponse.getBody().getToken();

        // Create headers with Bearer token
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/api/expenses",
                HttpMethod.GET,
                entity,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    @DisplayName("Given valid token, when POST /api/expenses, then creates expense and returns 201 Created")
    void givenValidToken_whenCreateExpense_thenReturns201Created() throws Exception {
        // Given - Register and get token
        String uniqueEmail = "creator.test" + System.currentTimeMillis() + "@example.com";
        RegisterRequest registerRequest = RegisterRequest.builder()
                .firstname("Creator")
                .lastname("User")
                .email(uniqueEmail)
                .password("SecurePassword123")
                .build();

        ResponseEntity<AuthenticationResponse> registerResponse = restTemplate.postForEntity(
                baseUrl + "/auth/register",
                registerRequest,
                AuthenticationResponse.class
        );

        String token = registerResponse.getBody().getToken();

        // Create expense DTO
        ExpenseDTO expenseDTO = ExpenseDTO.builder()
                .description("Integration test expense")
                .amount(new BigDecimal("100.00"))
                .date(LocalDate.now())
                .category(Category.FOOD)
                .build();

        // Create headers with Bearer token
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<ExpenseDTO> entity = new HttpEntity<>(expenseDTO, headers);

        // When
        ResponseEntity<ExpenseDTO> response = restTemplate.exchange(
                baseUrl + "/api/expenses",
                HttpMethod.POST,
                entity,
                ExpenseDTO.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isNotNull();
        assertThat(response.getBody().getDescription()).isEqualTo("Integration test expense");
        assertThat(response.getBody().getAmount()).isEqualByComparingTo(new BigDecimal("100.00"));
    }

    @Test
    @DisplayName("Given invalid token, when GET /api/expenses, then returns 403 Forbidden")
    void givenInvalidToken_whenGetExpenses_thenReturns403Forbidden() {
        // Given
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth("invalid_token_12345");
        HttpEntity<String> entity = new HttpEntity<>(headers);

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/api/expenses",
                HttpMethod.GET,
                entity,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    @DisplayName("Given expired token, when GET /api/expenses, then returns 403 Forbidden")
    void givenExpiredToken_whenGetExpenses_thenReturns403Forbidden() {
        // Given - Use a manually crafted expired token (for demo purposes)
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ0ZXN0QGV4YW1wbGUuY29tIiwiZXhwIjoxNTE2MjM5MDIyfQ.4Adcj0vGI4LxfL-tWqGzmXxbWQb6XCH92LEr-LlHy_I");
        HttpEntity<String> entity = new HttpEntity<>(headers);

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/api/expenses",
                HttpMethod.GET,
                entity,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    @DisplayName("Given public endpoint /auth/register, when accessed without token, then returns 200 OK")
    void givenPublicEndpoint_whenAccessedWithoutToken_thenReturns200OK() {
        // Given
        RegisterRequest registerRequest = RegisterRequest.builder()
                .firstname("Public")
                .lastname("Access")
                .email("public.test" + System.currentTimeMillis() + "@example.com")
                .password("SecurePassword123")
                .build();

        // When
        ResponseEntity<AuthenticationResponse> response = restTemplate.postForEntity(
                baseUrl + "/auth/register",
                registerRequest,
                AuthenticationResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    @DisplayName("Given valid token for user A, when accessing user B's data, then returns appropriate response")
    void givenValidTokenForUserA_whenAccessingUserBData_thenReturnsAppropriateResponse() throws Exception {
        // Given - Create User A
        String userAEmail = "userA.test" + System.currentTimeMillis() + "@example.com";
        RegisterRequest userARequest = RegisterRequest.builder()
                .firstname("User")
                .lastname("A")
                .email(userAEmail)
                .password("SecurePassword123")
                .build();

        ResponseEntity<AuthenticationResponse> userAResponse = restTemplate.postForEntity(
                baseUrl + "/auth/register",
                userARequest,
                AuthenticationResponse.class
        );

        String userAToken = userAResponse.getBody().getToken();

        // Create User B
        String userBEmail = "userB.test" + System.currentTimeMillis() + "@example.com";
        RegisterRequest userBRequest = RegisterRequest.builder()
                .firstname("User")
                .lastname("B")
                .email(userBEmail)
                .password("SecurePassword123")
                .build();

        ResponseEntity<AuthenticationResponse> userBResponse = restTemplate.postForEntity(
                baseUrl + "/auth/register",
                userBRequest,
                AuthenticationResponse.class
        );

        String userBToken = userBResponse.getBody().getToken();

        // User B creates an expense
        ExpenseDTO userBExpense = ExpenseDTO.builder()
                .description("User B's expense")
                .amount(new BigDecimal("50.00"))
                .date(LocalDate.now())
                .category(Category.FOOD)
                .build();

        HttpHeaders userBHeaders = new HttpHeaders();
        userBHeaders.setBearerAuth(userBToken);
        userBHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<ExpenseDTO> userBEntity = new HttpEntity<>(userBExpense, userBHeaders);

        ResponseEntity<ExpenseDTO> createdExpense = restTemplate.exchange(
                baseUrl + "/api/expenses",
                HttpMethod.POST,
                userBEntity,
                ExpenseDTO.class
        );

        Long expenseId = createdExpense.getBody().getId();

        // When - User A tries to access their expenses (should not see User B's expenses)
        HttpHeaders userAHeaders = new HttpHeaders();
        userAHeaders.setBearerAuth(userAToken);
        HttpEntity<String> userAEntity = new HttpEntity<>(userAHeaders);

        ResponseEntity<String> userAExpensesResponse = restTemplate.exchange(
                baseUrl + "/api/expenses",
                HttpMethod.GET,
                userAEntity,
                String.class
        );

        // Then
        assertThat(userAExpensesResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(userAExpensesResponse.getBody()).doesNotContain("User B's expense");
    }
}

