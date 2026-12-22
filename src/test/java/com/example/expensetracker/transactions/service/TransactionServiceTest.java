package com.example.expensetracker.transactions.service;

import com.example.expensetracker.transactions.domain.Transaction;
import com.example.expensetracker.transactions.domain.TransactionCategory;
import com.example.expensetracker.transactions.domain.TransactionType;
import com.example.expensetracker.transactions.dto.CreateTransactionRequest;
import com.example.expensetracker.transactions.dto.TransactionResponse;
import com.example.expensetracker.transactions.exception.TransactionValidationException;
import com.example.expensetracker.transactions.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TransactionServiceTest {

    private TransactionRepository repository;
    private TransactionService service;

    @BeforeEach
    void setUp() {
        repository = mock(TransactionRepository.class);
        service = new TransactionService(repository);
    }

    @Test
    void createsExpenseAndTrimsDescription() {
        CreateTransactionRequest request = validExpenseRequest();
        request.setDescription("  Groceries  ");

        Transaction saved = new Transaction();
        saved.setType(TransactionType.EXPENSE);
        saved.setAmount(request.getAmount());
        saved.setCategory(request.getCategory());
        saved.setTransactionDate(request.getTransactionDate());
        saved.setDescription("Groceries");

        when(repository.save(any(Transaction.class))).thenReturn(saved);

        TransactionResponse response = service.create(request);

        assertEquals(TransactionType.EXPENSE, response.getType());
        assertEquals("42.50", response.getAmount());
        assertEquals(TransactionCategory.FOOD, response.getCategory());
        assertEquals("Groceries", response.getDescription());
        assertEquals(request.getTransactionDate(), response.getTransactionDate());

        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(repository).save(captor.capture());
        assertEquals("Groceries", captor.getValue().getDescription());
        assertEquals(TransactionType.EXPENSE, captor.getValue().getType());
        assertEquals(new BigDecimal("42.50"), captor.getValue().getAmount());
        assertEquals(TransactionCategory.FOOD, captor.getValue().getCategory());
        assertEquals(request.getTransactionDate(), captor.getValue().getTransactionDate());
    }

    @Test
    void storesBlankDescriptionAsNull() {
        CreateTransactionRequest request = validExpenseRequest();
        request.setDescription("   ");

        Transaction saved = new Transaction();
        saved.setType(TransactionType.EXPENSE);
        saved.setAmount(request.getAmount());
        saved.setCategory(request.getCategory());
        saved.setTransactionDate(request.getTransactionDate());
        saved.setDescription(null);

        when(repository.save(any(Transaction.class))).thenReturn(saved);

        TransactionResponse response = service.create(request);

        assertNull(response.getDescription());
        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(repository).save(captor.capture());
        assertNull(captor.getValue().getDescription());
    }

    @Test
    void createsIncomeWithIncomeOnlyAndSharedCategories() {
        for (TransactionCategory category : new TransactionCategory[] {
                TransactionCategory.SALARY,
                TransactionCategory.FREELANCE,
                TransactionCategory.OTHER}) {
            CreateTransactionRequest request = validExpenseRequest();
            request.setType(TransactionType.INCOME);
            request.setCategory(category);
            request.setAmount(new BigDecimal("3000.00"));
            request.setDescription("  Monthly income  ");

            Transaction saved = new Transaction();
            saved.setType(TransactionType.INCOME);
            saved.setAmount(request.getAmount());
            saved.setCategory(category);
            saved.setTransactionDate(request.getTransactionDate());
            saved.setDescription("Monthly income");
            when(repository.save(any(Transaction.class))).thenReturn(saved);

            TransactionResponse response = service.create(request);

            assertEquals(TransactionType.INCOME, response.getType());
            assertEquals(category, response.getCategory());
            assertEquals("Monthly income", response.getDescription());
        }
    }

    @Test
    void rejectsExpenseOnlyCategoryForIncome() {
        CreateTransactionRequest request = validExpenseRequest();
        request.setType(TransactionType.INCOME);
        request.setCategory(TransactionCategory.FOOD);

        TransactionValidationException exception = assertThrows(
                TransactionValidationException.class,
                () -> service.create(request));

        assertEquals("Category is not valid for the selected transaction type",
                exception.getFieldErrors().get("category"));
        verify(repository, never()).save(any(Transaction.class));
    }

    @Test
    void rejectsIncomeCategoryForExpense() {
        CreateTransactionRequest request = validExpenseRequest();
        request.setCategory(TransactionCategory.SALARY);

        TransactionValidationException exception = assertThrows(
                TransactionValidationException.class,
                () -> service.create(request));

        assertNotNull(exception.getFieldErrors().get("category"));
        verify(repository, never()).save(any(Transaction.class));
    }

    @Test
    void rejectsNonPositiveOrOverPrecisionAmount() {
        CreateTransactionRequest zero = validExpenseRequest();
        zero.setAmount(BigDecimal.ZERO);
        assertThrows(TransactionValidationException.class, () -> service.create(zero));

        CreateTransactionRequest overPrecision = validExpenseRequest();
        overPrecision.setAmount(new BigDecimal("42.500"));
        assertThrows(TransactionValidationException.class, () -> service.create(overPrecision));

        verify(repository, never()).save(any(Transaction.class));
    }

    @Test
    void rejectsFutureDate() {
        CreateTransactionRequest request = validExpenseRequest();
        request.setTransactionDate(LocalDate.now().plusDays(1));

        TransactionValidationException exception = assertThrows(
                TransactionValidationException.class,
                () -> service.create(request));

        assertNotNull(exception.getFieldErrors().get("transactionDate"));
        verify(repository, never()).save(any(Transaction.class));
    }

    @Test
    void acceptsDescriptionWithExactly500CharactersAfterTrimming() {
        CreateTransactionRequest request = validExpenseRequest();
        request.setDescription("x".repeat(500));

        Transaction saved = savedExpense(request, "x".repeat(500));
        when(repository.save(any(Transaction.class))).thenReturn(saved);

        TransactionResponse response = service.create(request);

        assertEquals("x".repeat(500), response.getDescription());
    }

    @Test
    void rejectsDescriptionWith501CharactersAfterTrimming() {
        CreateTransactionRequest request = validExpenseRequest();
        request.setDescription("x".repeat(501));

        TransactionValidationException exception = assertThrows(
                TransactionValidationException.class,
                () -> service.create(request));

        assertEquals("Description must not exceed 500 characters",
                exception.getFieldErrors().get("description"));
        verify(repository, never()).save(any(Transaction.class));
    }

    @Test
    void acceptsRawDescriptionOver500CharactersWhenTrimmedTo500() {
        CreateTransactionRequest request = validExpenseRequest();
        request.setDescription(" ".repeat(50) + "x".repeat(500) + " ".repeat(50));

        Transaction saved = savedExpense(request, "x".repeat(500));
        when(repository.save(any(Transaction.class))).thenReturn(saved);

        TransactionResponse response = service.create(request);

        assertEquals("x".repeat(500), response.getDescription());
        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(repository).save(captor.capture());
        assertEquals("x".repeat(500), captor.getValue().getDescription());
    }

    private CreateTransactionRequest validExpenseRequest() {
        CreateTransactionRequest request = new CreateTransactionRequest();
        request.setType(TransactionType.EXPENSE);
        request.setAmount(new BigDecimal("42.50"));
        request.setCategory(TransactionCategory.FOOD);
        request.setTransactionDate(LocalDate.now());
        return request;
    }

    private Transaction savedExpense(CreateTransactionRequest request, String description) {
        Transaction saved = new Transaction();
        saved.setType(TransactionType.EXPENSE);
        saved.setAmount(request.getAmount());
        saved.setCategory(request.getCategory());
        saved.setTransactionDate(request.getTransactionDate());
        saved.setDescription(description);
        return saved;
    }
}
