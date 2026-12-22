package com.example.expensetracker.transactions.repository;

import com.example.expensetracker.transactions.domain.Transaction;
import com.example.expensetracker.transactions.domain.TransactionCategory;
import com.example.expensetracker.transactions.domain.TransactionType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@DataJpaTest
class TransactionRepositoryIntegrationTest {

    @Autowired
    private TransactionRepository transactionRepository;

    @Test
    void persistsTransactionWithApprovedMappings() {
        Transaction transaction = new Transaction();
        transaction.setType(TransactionType.EXPENSE);
        transaction.setAmount(new BigDecimal("42.50"));
        transaction.setCategory(TransactionCategory.FOOD);
        transaction.setTransactionDate(LocalDate.of(2026, 12, 22));
        transaction.setDescription("  Groceries  ");

        Transaction saved = transactionRepository.saveAndFlush(transaction);

        assertNotNull(saved.getId());
        assertNotNull(saved.getCreatedAt());
        assertEquals(TransactionType.EXPENSE, saved.getType());
        assertEquals(new BigDecimal("42.50"), saved.getAmount());
        assertEquals(TransactionCategory.FOOD, saved.getCategory());
        assertEquals(LocalDate.of(2026, 12, 22), saved.getTransactionDate());
        assertEquals("  Groceries  ", saved.getDescription());
    }

    @Test
    void persistsTransactionWithNullDescription() {
        Transaction transaction = new Transaction();
        transaction.setType(TransactionType.EXPENSE);
        transaction.setAmount(new BigDecimal("10.00"));
        transaction.setCategory(TransactionCategory.TRANSPORT);
        transaction.setTransactionDate(LocalDate.of(2026, 12, 23));
        transaction.setDescription(null);

        Transaction saved = transactionRepository.saveAndFlush(transaction);

        assertNotNull(saved.getId());
        assertNotNull(saved.getCreatedAt());
        assertEquals(TransactionType.EXPENSE, saved.getType());
        assertEquals(new BigDecimal("10.00"), saved.getAmount());
        assertEquals(TransactionCategory.TRANSPORT, saved.getCategory());
        assertEquals(LocalDate.of(2026, 12, 23), saved.getTransactionDate());
        assertNull(saved.getDescription());
    }

    @Test
    void persistsIncomeTransactionWithSalaryCategory() {
        Transaction transaction = new Transaction();
        transaction.setType(TransactionType.INCOME);
        transaction.setAmount(new BigDecimal("3000.00"));
        transaction.setCategory(TransactionCategory.SALARY);
        transaction.setTransactionDate(LocalDate.of(2026, 12, 22));
        transaction.setDescription("Monthly salary");

        Transaction saved = transactionRepository.saveAndFlush(transaction);

        assertNotNull(saved.getId());
        assertNotNull(saved.getCreatedAt());
        assertEquals(TransactionType.INCOME, saved.getType());
        assertEquals(TransactionCategory.SALARY, saved.getCategory());
        assertEquals(new BigDecimal("3000.00"), saved.getAmount());
        assertEquals("Monthly salary", saved.getDescription());
    }

    @Test
    void persistsExpenseWithNullDescription() {
        Transaction transaction = new Transaction();
        transaction.setType(TransactionType.EXPENSE);
        transaction.setAmount(new BigDecimal("10.00"));
        transaction.setCategory(TransactionCategory.OTHER);
        transaction.setTransactionDate(LocalDate.of(2026, 12, 22));
        transaction.setDescription(null);

        Transaction saved = transactionRepository.saveAndFlush(transaction);

        assertNotNull(saved.getId());
        assertNull(saved.getDescription());
    }
}
