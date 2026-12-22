package com.example.expensetracker.transactions.controller;

import com.example.expensetracker.transactions.domain.TransactionCategory;
import com.example.expensetracker.transactions.domain.TransactionType;
import com.example.expensetracker.transactions.dto.CreateTransactionRequest;
import com.example.expensetracker.transactions.dto.TransactionResponse;
import com.example.expensetracker.transactions.exception.TransactionValidationException;
import com.example.expensetracker.transactions.service.TransactionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TransactionService transactionService;

    @Test
    void returns201ForValidExpense() throws Exception {
        CreateTransactionRequest request = validExpenseRequest();
        TransactionResponse response = new TransactionResponse(
                1L,
                TransactionType.EXPENSE,
                new BigDecimal("42.50"),
                TransactionCategory.FOOD,
                request.getTransactionDate(),
                "Groceries",
                LocalDateTime.of(2026, 12, 22, 10, 30));

        when(transactionService.create(any(CreateTransactionRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.type").value("EXPENSE"))
                .andExpect(jsonPath("$.amount").value("42.50"))
                .andExpect(jsonPath("$.category").value("FOOD"))
                .andExpect(jsonPath("$.description").value("Groceries"));
    }

    @Test
    void returns400ForInvalidCategoryTypeCombination() throws Exception {
        CreateTransactionRequest request = validExpenseRequest();
        request.setCategory(TransactionCategory.SALARY);

        when(transactionService.create(any(CreateTransactionRequest.class)))
                .thenThrow(new TransactionValidationException(
                        Map.of("category", "Category is not valid for the selected transaction type")));

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Transaction validation failed"))
                .andExpect(jsonPath("$.fieldErrors.category").exists());
    }

    @Test
    void returns201ForValidIncome() throws Exception {
        CreateTransactionRequest request = validExpenseRequest();
        request.setType(TransactionType.INCOME);
        request.setCategory(TransactionCategory.SALARY);
        request.setDescription("Monthly salary");
        TransactionResponse response = new TransactionResponse(
                2L,
                TransactionType.INCOME,
                new BigDecimal("3000.00"),
                TransactionCategory.SALARY,
                request.getTransactionDate(),
                "Monthly salary",
                LocalDateTime.of(2026, 12, 22, 10, 30));

        when(transactionService.create(any(CreateTransactionRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("INCOME"))
                .andExpect(jsonPath("$.category").value("SALARY"))
                .andExpect(jsonPath("$.amount").value("3000.00"));
    }

    @Test
    void returns400ForIncomeCategoryMismatch() throws Exception {
        CreateTransactionRequest request = validExpenseRequest();
        request.setType(TransactionType.INCOME);
        request.setCategory(TransactionCategory.FOOD);

        when(transactionService.create(any(CreateTransactionRequest.class)))
                .thenThrow(new TransactionValidationException(
                        Map.of("category", "Category is not valid for the selected transaction type")));

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Transaction validation failed"))
                .andExpect(jsonPath("$.fieldErrors.category").exists());
    }

    @Test
    void returns400ForMissingRequiredField() throws Exception {
        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"EXPENSE\",\"amount\":\"42.50\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Transaction validation failed"))
                .andExpect(jsonPath("$.fieldErrors.category").exists())
                .andExpect(jsonPath("$.fieldErrors.transactionDate").exists());
    }

    private CreateTransactionRequest validExpenseRequest() {
        CreateTransactionRequest request = new CreateTransactionRequest();
        request.setType(TransactionType.EXPENSE);
        request.setAmount(new BigDecimal("42.50"));
        request.setCategory(TransactionCategory.FOOD);
        request.setTransactionDate(LocalDate.of(2026, 12, 22));
        request.setDescription("Groceries");
        return request;
    }
}
